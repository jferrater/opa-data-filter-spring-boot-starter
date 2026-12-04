package opa.datafilter.core.ast.db.query.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import opa.datafilter.core.ast.db.query.TestBase;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import opa.datafilter.core.ast.db.query.model.response.Term;
import opa.datafilter.core.ast.db.query.model.response.Value;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

/**
 * @author joffryferrater
 */
public class OpaOpaCompilerResponseDeserializationTest extends TestBase {

    /*
     * Deserialize sample compiler response file from OPA (test classpath: opa-compiler-response.json)
     */
    @Test
    void shouldDeserializeOpaResponse() throws IOException {
        OpaCompilerResponse opaCompilerResponse = opaCompilerResponse();

        List<List<Predicate>> queries = opaCompilerResponse.getResult().getQueries();
        assertThat(queries.size(), is(2));

        List<Predicate> predicateList1 = queries.get(0);
        assertThat(predicateList1.size(), is(2));

        Predicate predicate1 = predicateList1.get(0);
        List<Term> terms = predicate1.getTerms();
        Term term1 = terms.get(0);
        assertThat(term1.getType(), is("ref"));
        Object term1Value = term1.getValue();
        assertThat(term1Value instanceof ArrayList, is(true));
        List<Value> valueList1 = (List<Value>) term1Value;
        Value value1 = valueList1.get(0);
        assertThat(value1.getType(), is("var"));
        assertThat(value1.getValues(), is("eq"));

        Term term2 = terms.get(1);
        assertThat(term2.getType(), is("string"));
        assertThat(term2.getValue() instanceof String, is(true));
        assertThat(term2.getValue(), is("alice"));

        List<Predicate> predicateList2 = queries.get(1);
        assertThat(predicateList2.size(), is(3));
    }

    @Test
    void shouldDeserializeNullTypeTerm() throws IOException {
        String json = """
                {"result":{"queries":[[{"index":0,"terms":[
                  {"type":"ref","value":[{"type":"var","value":"eq"}]},
                  {"type":"ref","value":[{"type":"var","value":"data"},{"type":"string","value":"pets"},{"type":"var","value":"$0"},{"type":"string","value":"owner"}]},
                  {"type":"null","value":{}}
                ]}]]}}
                """;
        OpaCompilerResponse response = new ObjectMapper().readValue(json, OpaCompilerResponse.class);

        Term nullTerm = response.getResult().getQueries().get(0).get(0).getTerms().get(2);

        assertThat(nullTerm.getType(), is("null"));
        assertThat(nullTerm.getValue(), is(nullValue()));
    }

}
