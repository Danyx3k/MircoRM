package co.hospital.MicroRM.infrastructure.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

/**
 * Si Infisical (o el entorno) define solo {@code AUTH0_DOMAIN} (host del tenant) y no
 * {@code AUTH0_ISSUER_URI}, construye el issuer OpenID esperado por Spring Security OAuth2.
 */
public class Auth0IssuerFromDomainEnvironmentPostProcessor implements EnvironmentPostProcessor {

	private static final String KEY_ISSUER = "AUTH0_ISSUER_URI";
	private static final String KEY_DOMAIN = "AUTH0_DOMAIN";

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		if (StringUtils.hasText(environment.getProperty(KEY_ISSUER))) {
			return;
		}
		String domain = environment.getProperty(KEY_DOMAIN);
		if (!StringUtils.hasText(domain)) {
			return;
		}
		String d = domain.trim();
		String issuer;
		if (d.startsWith("http://") || d.startsWith("https://")) {
			issuer = d.endsWith("/") ? d : d + "/";
		} else {
			issuer = "https://" + d.replaceFirst("^/+", "") + "/";
		}
		Map<String, Object> map = new HashMap<>();
		map.put(KEY_ISSUER, issuer);
		environment.getPropertySources().addFirst(new MapPropertySource("micrormAuth0IssuerFromDomain", map));
	}
}
