package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.response.TeacherAiQueryResponse;
import org.hrdroom.hrdroombackend.service.DashboardService;
import org.hrdroom.hrdroombackend.service.QuestionRouter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnExpression("'${gemini.api-key:}' != ''")
public class KeywordQuestionRouter implements QuestionRouter {

    private final DashboardService dashboardService;

    private List<Intent> intents;

    private record Intent(
            String id,
            Pattern pattern,
            String sourcePath,
            Supplier<Object> handler,
            Function<Object, String> messageFn
    ) {
    }

    private List<Intent> intents() {
        if (intents == null) {
            intents = List.of(
                    new Intent(
                            "at-risk-students",
                            compile("at[- ]?risk|falling behind|struggling|need(s)? help"
                                    + "|low (perform|grade|score)|weak student"),
                            "service:DashboardService.getTeacherStudentProgress",
                            dashboardService::getTeacherStudentProgress,
                            payload -> "Returned " + sizeOf(payload)
                                    + " at-risk student(s) from your dashboard."
                    ),
                    new Intent(
                            "current-tasks",
                            compile("(current|active|pending|ongoing) (task|assessment|assignment)"),
                            "service:DashboardService.getTeacherCurrentTasks",
                            dashboardService::getTeacherCurrentTasks,
                            payload -> "Returned " + sizeOf(payload)
                                    + " current task(s) from your dashboard."
                    ),
                    new Intent(
                            "recent-tasks",
                            compile("(recent|latest|new) (task|assessment|assignment)"
                                    + "|what (did|have) i (created|made|added)"),
                            "service:DashboardService.getTeacherRecentTasks",
                            dashboardService::getTeacherRecentTasks,
                            payload -> "Returned " + sizeOf(payload)
                                    + " recent task(s) from your dashboard."
                    ),
                    new Intent(
                            "submission-trend",
                            compile("submission (trend|history|over time|timeline|weekly|chart)"),
                            "service:DashboardService.getTeacherSubmissionTrend",
                            dashboardService::getTeacherSubmissionTrend,
                            payload -> "Returned the weekly submission trend from your dashboard."
                    ),
                    new Intent(
                            "reminders",
                            compile("remind(er)?s?|(what|anything) (due|coming up|upcoming|soon)"
                                    + "|next meeting"),
                            "service:DashboardService.getTeacherReminder",
                            dashboardService::getTeacherReminder,
                            payload -> "Returned your upcoming reminders from the dashboard."
                    ),
                    new Intent(
                            "teacher-summary",
                            compile("(class|teacher|my) (summary|overview|stats|statistics|metrics|kpi)"
                                    + "|dashboard summary"),
                            "service:DashboardService.getTeacherSummary",
                            dashboardService::getTeacherSummary,
                            payload -> "Returned your teacher summary panel."
                    ),
                    new Intent(
                            "full-dashboard",
                            compile("(show|give|open) (me )?(my )?dashboard|everything at a glance"),
                            "service:DashboardService.getTeacherDashboard",
                            dashboardService::getTeacherDashboard,
                            payload -> "Returned your full teacher dashboard."
                    )
            );
        }
        return intents;
    }

    @Override
    public Optional<TeacherAiQueryResponse> tryRoute(String question) {
        if (question == null || question.isBlank()) {
            return Optional.empty();
        }
        for (Intent intent : intents()) {
            if (intent.pattern().matcher(question).find()) {
                log.info("Routing question to intent={} source={}", intent.id(), intent.sourcePath());
                Object payload = intent.handler().get();
                String message = intent.messageFn().apply(payload);
                return Optional.of(new TeacherAiQueryResponse(
                        question,
                        intent.sourcePath(),
                        null,
                        sizeOfOrNull(payload),
                        payload,
                        message
                ));
            }
        }
        return Optional.empty();
    }

    private static Pattern compile(String regex) {
        return Pattern.compile("\\b(?:" + regex + ")", Pattern.CASE_INSENSITIVE);
    }

    private static int sizeOf(Object payload) {
        return payload instanceof List<?> list ? list.size() : 1;
    }

    private static Integer sizeOfOrNull(Object payload) {
        return payload instanceof List<?> list ? list.size() : null;
    }
}
