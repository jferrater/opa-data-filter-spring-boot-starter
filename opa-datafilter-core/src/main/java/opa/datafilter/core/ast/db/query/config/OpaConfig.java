package opa.datafilter.core.ast.db.query.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

/**
 * @author joffryferrater
 */
@Configuration
@ConfigurationProperties(prefix = "opa.authorization")
public class OpaConfig {

    /**
     * Enable OPA data filter authorization
     */
    private boolean dataFilterEnabled = true;
    /**
     * The OPA compile API endpoint. Set default for localhost suitable for sidecar pattern deployment
     */
    private String url = "http://localhost:8181/v1/compile";

    public OpaConfig() {
    }

    public boolean isDataFilterEnabled() {
        return dataFilterEnabled;
    }

    public void setDataFilterEnabled(boolean dataFilterEnabled) {
        this.dataFilterEnabled = dataFilterEnabled;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OpaConfig opaConfig = (OpaConfig) o;
        return dataFilterEnabled == opaConfig.dataFilterEnabled && Objects.equals(url, opaConfig.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dataFilterEnabled, url);
    }

    @Override
    public String toString() {
        return "OpaConfig{" +
                "dataFilterEnabled=" + dataFilterEnabled +
                ", url='" + url + '\'' +
                '}';
    }
}
