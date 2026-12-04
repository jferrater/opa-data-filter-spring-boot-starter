package opa.datafilter.core.ast.db.query;

import opa.datafilter.core.ast.db.query.elements.SqlPredicate;
import opa.datafilter.core.ast.db.query.model.response.OpaCompilerResponse;
import opa.datafilter.core.ast.db.query.model.response.Predicate;
import opa.datafilter.core.ast.db.query.model.response.Term;
import opa.datafilter.core.ast.db.query.model.response.Value;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static opa.datafilter.core.ast.db.query.model.OpaConstants.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * @author joffryferrater
 */
class PredicateConverterTest extends TestBase {

    private PredicateConverter target;

    @BeforeEach
    void setUp() throws IOException {
        OpaCompilerResponse opaCompilerResponse = opaCompilerResponse();
        List<List<Predicate>> queries = opaCompilerResponse.getResult().getQueries();
        Predicate predicate = queries.iterator().next().get(0);
        target = new PredicateConverter(predicate);
    }

    @Test
    void shouldConvertTermToSqlQuery() {
        SqlPredicate result = target.astToSqlPredicate();

        assertThat(result.getOperator(), is("="));
        assertThat(result.getLeftExpression(), is("pets.owner"));
        assertThat(result.getRightExpression(), is("alice"));
    }

    @Test
    void shouldTestBooleanOperator() {
        assertThat(target.getOperatorFromValue(EQ), is("="));
        assertThat(target.getOperatorFromValue(EQUAL), is("="));
        assertThat(target.getOperatorFromValue("=="), is("="));
        assertThat(target.getOperatorFromValue(NEQ), is("<>"));
        assertThat(target.getOperatorFromValue("!="), is("<>"));
        assertThat(target.getOperatorFromValue(LT), is("<"));
        assertThat(target.getOperatorFromValue(LTE), is("<="));
        assertThat(target.getOperatorFromValue(GT), is(">"));
        assertThat(target.getOperatorFromValue(GTE), is(">="));
    }

    @Test
    void shouldInvertOperatorWhenOperandsAreInverted() {
        // Simulates: 10 < pets.age -> inverted to pets.age > 10
        Term op = new Term("ref", List.of(new Value("var", "lt")));
        Term leftLiteral = new Term("number", 10L);
        Term rightRef = new Term("ref", List.of(
                new Value("var", "data"),
                new Value("string", "pets"),
                new Value("var", "$02"),
                new Value("string", "age")
        ));

        Predicate predicate = new Predicate(0, List.of(op, leftLiteral, rightRef));
        PredicateConverter converter = new PredicateConverter(predicate);

        SqlPredicate sqlPredicate = converter.astToSqlPredicate();
        assertThat(sqlPredicate.getLeftExpression(), is("pets.age"));
        assertThat(sqlPredicate.getOperator(), is(">")); // < inverted to >
        assertThat(sqlPredicate.getRightExpression(), is(10L));
    }

    @Test
    void shouldNegateOperatorWhenPredicateIsNegated() {
        // Simulates: not (pets.owner = "alice") -> pets.owner <> "alice"
        Term op = new Term("ref", List.of(new Value("var", "eq")));
        Term leftRef = new Term("ref", List.of(
                new Value("var", "data"),
                new Value("string", "pets"),
                new Value("var", "$02"),
                new Value("string", "owner")
        ));
        Term rightLiteral = new Term("string", "alice");

        Predicate predicate = new Predicate(0, true, List.of(op, leftRef, rightLiteral));
        PredicateConverter converter = new PredicateConverter(predicate);

        SqlPredicate sqlPredicate = converter.astToSqlPredicate();
        assertThat(sqlPredicate.getLeftExpression(), is("pets.owner"));
        assertThat(sqlPredicate.getOperator(), is("<>")); // = negated to <>
        assertThat(sqlPredicate.getRightExpression(), is("alice"));
    }

    @Test
    void shouldHandleNestedReferencePath() {
        // Simulates: data.pets[$02].address.city = "Stockholm"
        Term op = new Term("ref", List.of(new Value("var", "eq")));
        Term leftRef = new Term("ref", List.of(
                new Value("var", "data"),
                new Value("string", "pets"),
                new Value("var", "$02"),
                new Value("string", "address"),
                new Value("string", "city")
        ));
        Term rightLiteral = new Term("string", "Stockholm");

        Predicate predicate = new Predicate(0, List.of(op, leftRef, rightLiteral));
        PredicateConverter converter = new PredicateConverter(predicate);

        SqlPredicate sqlPredicate = converter.astToSqlPredicate();
        assertThat(sqlPredicate.getLeftExpression(), is("pets.address.city"));
        assertThat(sqlPredicate.getOperator(), is("="));
        assertThat(sqlPredicate.getRightExpression(), is("Stockholm"));
    }

    @Test
    void shouldHandleReferenceWithoutDataPrefix() {
        // Simulates: pets[$02].owner = "alice"
        Term op = new Term("ref", List.of(new Value("var", "eq")));
        Term leftRef = new Term("ref", List.of(
                new Value("string", "pets"),
                new Value("var", "$02"),
                new Value("string", "owner")
        ));
        Term rightLiteral = new Term("string", "alice");

        Predicate predicate = new Predicate(0, List.of(op, leftRef, rightLiteral));
        PredicateConverter converter = new PredicateConverter(predicate);

        SqlPredicate sqlPredicate = converter.astToSqlPredicate();
        assertThat(sqlPredicate.getLeftExpression(), is("pets.owner"));
        assertThat(sqlPredicate.getOperator(), is("="));
    }

    @Test
    void shouldReturnNullForEmptyPredicateOrInvalidTerms() {
        assertThat(new PredicateConverter(null).astToSqlPredicate(), is(nullValue()));
        assertThat(new PredicateConverter(new Predicate(0, List.of())).astToSqlPredicate(), is(nullValue()));
        assertThat(new PredicateConverter(new Predicate(0, List.of(new Term("string", "eq")))).astToSqlPredicate(), is(nullValue()));
    }

    @Test
    void shouldConvertMemberOperatorToInClause() {
        Term op = new Term("ref", List.of(new Value("var", "internal"), new Value("string", "member_2")));
        Term leftRef = new Term("ref", List.of(
                new Value("var", "data"),
                new Value("string", "pets"),
                new Value("var", "$02"),
                new Value("string", "owner")
        ));
        Term arrayTerm = new Term("array", List.of(
                new Value("string", "alice"),
                new Value("string", "bob")
        ));

        Predicate predicate = new Predicate(0, List.of(op, leftRef, arrayTerm));
        SqlPredicate result = new PredicateConverter(predicate).astToSqlPredicate();

        assertThat(result.getOperator(), is("IN"));
        assertThat(result.getLeftExpression(), is("pets.owner"));
        assertThat((List<?>) result.getRightExpression(), is(List.of("alice", "bob")));
    }

    @Test
    void shouldReturnNullForEmptyMemberOperatorArray() {
        Term op = new Term("ref", List.of(new Value("var", "internal"), new Value("string", "member_2")));
        Term leftRef = new Term("ref", List.of(
                new Value("var", "data"),
                new Value("string", "pets"),
                new Value("var", "$02"),
                new Value("string", "owner")
        ));
        Term emptyArray = new Term("array", List.of());

        Predicate predicate = new Predicate(0, List.of(op, leftRef, emptyArray));
        SqlPredicate result = new PredicateConverter(predicate).astToSqlPredicate();

        assertThat(result, is(nullValue()));
    }

    @Test
    void shouldTestCompatibilityWithOPAversion023() throws Exception {
        OpaCompilerResponse opaCompilerResponseV023 = opaV23CompilerResponse();
        List<List<Predicate>> queriesV023 = opaCompilerResponseV023.getResult().getQueries();
        Predicate predicateV023 = queriesV023.iterator().next().get(0);

        target = new PredicateConverter(predicateV023);
        SqlPredicate result = target.astToSqlPredicate();

        assertThat(result.getOperator(), is("="));
        assertThat(result.getLeftExpression(), is("pets.owner"));
        assertThat(result.getRightExpression(), is("alice"));
    }
}
