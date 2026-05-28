package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hrdroom.hrdroombackend.model.response.TeacherAiQueryResponse;
import org.hrdroom.hrdroombackend.model.response.TeacherSuggestionStatsResponse;
import org.hrdroom.hrdroombackend.service.DashboardService;
import org.hrdroom.hrdroombackend.service.QuestionRouter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnExpression("'${gemini.api-key:}' != ''")
public class KeywordQuestionRouter implements QuestionRouter {

    private final DashboardService dashboardService;

    static final String GENERAL_MESSAGE_SOURCE = "fixed:general-message";

    static final String GENERAL_MESSAGE_RESPONSE =
            "Hello! Please ask a question related to this system so I can help you properly. "
                    + "For example, you can ask about at-risk students, your current tasks, "
                    + "or your dashboard summary.";

    private static final Set<String> CASUAL_MESSAGES = Set.of(
            "hi", "hello", "hey", "heyy", "heyyy", "hiya", "heya", "yo", "sup",
            "wassup", "wazzup", "greetings",
            "hi there", "hello there", "hey there",
            "good morning", "good afternoon", "good evening", "good night",
            "how are you", "how are you doing", "how are you today",
            "how r u", "how ru", "how r you",
            "hows it going", "how is it going",
            "how about now", "how about you",
            "whats up",
            "nice to meet you",
            "who are you", "what can you do", "what do you do",
            "thanks", "thank you", "thx", "ty",
            "ok", "okay", "okey", "cool", "nice",
            "bye", "goodbye", "good bye", "see you", "see ya"
    );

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
                            "high-gpa-students",
                            compile("high (average )?(score|grade|gpa)|high(est)? gpa"
                                    + "|gpa|top (perform|student|scor)"),
                            "service:DashboardService.getTeacherSuggestionStats",
                            dashboardService::getTeacherSuggestionStats,
                            payload -> "There are " + stats(payload).highGpaStudents()
                                    + " student(s) with a high average score (GPA of 85 or above). "
                                    + "You can review the breakdown in the results below."
                    ),
                    new Intent(
                            "submission-habits",
                            compile("regularly submit|submit.*(on[- ]?time|late)"
                                    + "|on[- ]?time or late|submission habit"),
                            "service:DashboardService.getTeacherSuggestionStats",
                            dashboardService::getTeacherSuggestionStats,
                            payload -> stats(payload).onTimeStudents()
                                    + " student(s) have submitted assignments on time and "
                                    + stats(payload).lateStudents()
                                    + " student(s) have submitted late. "
                                    + "The full breakdown is shown in the results below."
                    ),
                    new Intent(
                            "dropout-risk",
                            compile("drop(ping)?[- ]?out|at risk of drop|risk of (dropping|leaving|failing)"),
                            "service:DashboardService.getTeacherSuggestionStats",
                            dashboardService::getTeacherSuggestionStats,
                            payload -> "There are " + stats(payload).atRiskStudents()
                                    + " student(s) currently at risk of dropping out "
                                    + "(average score of 49 or below). "
                                    + "Please review the details in the results below."
                    ),
                    new Intent(
                            "at-risk-students",
                            compile("at[- ]?risk|falling behind|struggling|need(s)? help"
                                    + "|low (perform|grade|score)|weak student"),
                            "service:DashboardService.getTeacherStudentProgress",
                            dashboardService::getTeacherStudentProgress,
                            payload -> "I found " + sizeOf(payload)
                                    + " student(s) who may need additional support. "
                                    + "You can review their progress details in the results below."
                    ),
                    new Intent(
                            "current-tasks",
                            compile("(current|active|pending|ongoing) (task|assessment|assignment)"),
                            "service:DashboardService.getTeacherCurrentTasks",
                            dashboardService::getTeacherCurrentTasks,
                            payload -> "You currently have " + sizeOf(payload)
                                    + " active task(s). The full list is available in the results below."
                    ),
                    new Intent(
                            "recent-tasks",
                            compile("(recent|latest|new) (task|assessment|assignment)"
                                    + "|what (did|have) i (created|made|added)"),
                            "service:DashboardService.getTeacherRecentTasks",
                            dashboardService::getTeacherRecentTasks,
                            payload -> "Here are your " + sizeOf(payload)
                                    + " most recent task(s), shown in the results below."
                    ),
                    new Intent(
                            "submission-trend",
                            compile("submission (trend|history|over time|timeline|weekly|chart)"),
                            "service:DashboardService.getTeacherSubmissionTrend",
                            dashboardService::getTeacherSubmissionTrend,
                            payload -> "Here is your weekly submission trend. "
                                    + "You can review the breakdown in the results below."
                    ),
                    new Intent(
                            "reminders",
                            compile("remind(er)?s?|(what|anything) (due|coming up|upcoming|soon)"
                                    + "|next meeting"),
                            "service:DashboardService.getTeacherReminder",
                            dashboardService::getTeacherReminder,
                            payload -> "Here are your upcoming reminders. "
                                    + "Please review them in the results below."
                    ),
                    new Intent(
                            "teacher-summary",
                            compile("(class|teacher|my) (summary|overview|stats|statistics|metrics|kpi)"
                                    + "|dashboard summary"),
                            "service:DashboardService.getTeacherSummary",
                            dashboardService::getTeacherSummary,
                            payload -> "Here is a summary of your teaching activity. "
                                    + "The key metrics are shown in the results below."
                    ),
                    new Intent(
                            "full-dashboard",
                            compile("(show|give|open) (me )?(my )?dashboard|everything at a glance"),
                            "service:DashboardService.getTeacherDashboard",
                            dashboardService::getTeacherDashboard,
                            payload -> "Here is your full teacher dashboard. "
                                    + "All sections are included in the results below."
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
        if (isCasual(question)) {
            log.info("Detected general/casual message, returning fixed guidance instead of calling AI");
            return Optional.of(new TeacherAiQueryResponse(
                    question,
                    GENERAL_MESSAGE_SOURCE,
                    null,
                    null,
                    null,
                    GENERAL_MESSAGE_RESPONSE
            ));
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

    private static boolean isCasual(String question) {
        String normalized = question.toLowerCase()
                .replace("'", "")
                .replace("’", "")
                .replaceAll("[^a-z ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return CASUAL_MESSAGES.contains(normalized);
    }

    private static Pattern compile(String regex) {
        return Pattern.compile("\\b(?:" + regex + ")", Pattern.CASE_INSENSITIVE);
    }

    private static TeacherSuggestionStatsResponse stats(Object payload) {
        return (TeacherSuggestionStatsResponse) payload;
    }

    private static int sizeOf(Object payload) {
        return payload instanceof List<?> list ? list.size() : 1;
    }

    private static Integer sizeOfOrNull(Object payload) {
        return payload instanceof List<?> list ? list.size() : null;
    }
}
