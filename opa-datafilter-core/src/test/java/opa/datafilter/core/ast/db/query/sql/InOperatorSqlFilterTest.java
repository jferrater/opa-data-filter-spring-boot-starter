package opa.datafilter.core.ast.db.query.sql;

import com.fasterxml.jackson.databind.ObjectMapper;
import opa.datafilter.core.ast.db.query.TestBase;
import opa.datafilter.core.ast.db.query.model.request.PartialRequest;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * @author joffryferrater
 */
class InOperatorSqlFilterTest extends TestBase {

    private static OpaCompilerResponse inOperatorResponse;
    private static final PartialRequest PARTIAL_REQUEST = PartialRequest.builder()
            .unknowns(Set.of("data.pets")).build();

    @BeforeAll
    static void loadFixtures() throws IOException {
        String json = Files.readString(Paths.get("src/test/resources/opa-compiler-response-in-operator.json"));
        inOperatorResponse = new ObjectMapper().readValue(json, OpaCompilerResponse.class);
    }

    @Test
    void shouldGenerateInClauseForMemberOperator() {
        AstToSql target = new AstToSql(inOperatorResponse);
        String sql = target.getSqlQueryStatements(PARTIAL_REQUEST);

        assertThat(sql, containsString("pets.location = 'seattle'"));
        assertThat(sql, containsString("pets.location = 'soma'"));
        assertThat(sql, containsString("pets.location IS NULL"));
        assertThat(sql, containsString("pets.id IN ('p001', 'p002', 'p003')"));
        assertThat(sql, containsString(" OR "));
    }

    @Test
    void shouldReturnAllRowsWhenUnconditionalPermit() throws IOException {
        String json = """
                {"result":{"queries":[
                  [],
                  [{"index":0,"terms":[
                    {"type":"ref","value":[{"type":"var","value":"internal"},{"type":"string","value":"member_2"}]},
                    {"type":"ref","value":[{"type":"var","value":"data"},{"type":"string","value":"pets"},{"type":"var","value":"$23"},{"type":"string","value":"id"}]},
                    {"type":"array","value":[{"type":"string","value":"p001"}]}
                  ]}]
                ]}}
                """;
        OpaCompilerResponse response = new ObjectMapper().readValue(json, OpaCompilerResponse.class);
        AstToSql target = new AstToSql(response);

        String sql = target.getSqlQueryStatements(PARTIAL_REQUEST);

        assertThat(sql, is("SELECT * FROM pets;"));
        assertThat(sql, not(containsString("WHERE")));
    }

    @Test
    void shouldSkipEmptyInClause() throws IOException {
        String json = """
                {"result":{"queries":[
                  [{"index":0,"terms":[
                    {"type":"ref","value":[{"type":"var","value":"eq"}]},
                    {"type":"ref","value":[{"type":"var","value":"data"},{"type":"string","value":"pets"},{"type":"var","value":"$12"},{"type":"string","value":"location"}]},
                    {"type":"null","value":{}}
                  ]}],
                  [{"index":0,"terms":[
                    {"type":"ref","value":[{"type":"var","value":"internal"},{"type":"string","value":"member_2"}]},
                    {"type":"ref","value":[{"type":"var","value":"data"},{"type":"string","value":"pets"},{"type":"var","value":"$23"},{"type":"string","value":"id"}]},
                    {"type":"array","value":[]}
                  ]}]
                ]}}
                """;
        OpaCompilerResponse response = new ObjectMapper().readValue(json, OpaCompilerResponse.class);
        AstToSql target = new AstToSql(response);

        String sql = target.getSqlQueryStatements(PARTIAL_REQUEST);

        assertThat(sql, containsString("pets.location IS NULL"));
        assertThat(sql, not(containsString("IN (")));
    }
}
