package opa.datafilter.core.ast.db.query.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;
import java.util.Objects;

/**
 * @author joffryferrater
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Subject {

    private String user;
    private String jwt;
    private Map<String, String> attributes;

    public Subject() {
    }

    public Subject(String user, String jwt, Map<String, String> attributes) {
        this.user = user;
        this.jwt = jwt;
        this.attributes = attributes;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getJwt() {
        return jwt;
    }

    public void setJwt(String jwt) {
        this.jwt = jwt;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Subject subject = (Subject) o;
        return Objects.equals(user, subject.user) &&
                Objects.equals(jwt, subject.jwt) &&
                Objects.equals(attributes, subject.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, jwt, attributes);
    }

    @Override
    public String toString() {
        return "Subject{" +
                "user='" + user + '\'' +
                ", jwt='" + jwt + '\'' +
                ", attributes=" + attributes +
                '}';
    }
}
