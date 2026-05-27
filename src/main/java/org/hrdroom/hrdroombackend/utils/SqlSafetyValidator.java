package org.hrdroom.hrdroombackend.utils;

import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.hrdroom.hrdroombackend.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Slf4j
@Component
public class SqlSafetyValidator {

    private static final int MAX_SQL_LENGTH = 4000;
    private static final int DEFAULT_LIMIT = 200;

    private static final Pattern FORBIDDEN = Pattern.compile(
            "\\b(INSERT|UPDATE|DELETE|DROP|TRUNCATE|ALTER|CREATE|GRANT|REVOKE|"
                    + "COPY|MERGE|VACUUM|CALL|EXECUTE|DO|RETURNING|LOCK|REINDEX|"
                    + "ATTACH|DETACH|SET|RESET)\\b",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern HAS_LIMIT = Pattern.compile(
            "\\bLIMIT\\b", Pattern.CASE_INSENSITIVE);

    public String assertReadOnlySelectAndEnforceLimit(String rawSql) {
        if (rawSql == null || rawSql.isBlank()) {
            throw new BadRequestException("AI returned an empty SQL query");
        }

        String sql = rawSql.trim();
        if (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1).trim();
        }

        if (sql.length() > MAX_SQL_LENGTH) {
            throw new BadRequestException("Generated SQL exceeds maximum length");
        }

        String upper = sql.toUpperCase();
        if (!(upper.startsWith("SELECT") || upper.startsWith("WITH"))) {
            throw new BadRequestException("Only SELECT/WITH queries are allowed");
        }

        if (FORBIDDEN.matcher(sql).find()) {
            throw new BadRequestException("Forbidden SQL keyword detected");
        }

        if (sql.contains(";")) {
            throw new BadRequestException("Multiple SQL statements are not allowed");
        }

        try {
            Statement stmt = CCJSqlParserUtil.parse(sql);
            if (!(stmt instanceof Select select)) {
                throw new BadRequestException("Only SELECT queries are allowed");
            }
            if (!(select instanceof PlainSelect) && select.getWithItemsList() == null) {
                throw new BadRequestException("Unsupported SELECT structure");
            }
        } catch (JSQLParserException e) {
            log.warn("Generated SQL failed AST validation: {}", e.getMessage());
            throw new BadRequestException("Generated SQL is not a valid SELECT statement");
        }

        if (!HAS_LIMIT.matcher(sql).find()) {
            sql = sql + " LIMIT " + DEFAULT_LIMIT;
        }

        return sql;
    }
}
