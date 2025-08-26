package com.nium.virtual.card.issuance;

import com.nium.virtual.card.issuance.config.security.CustomApiKeyAuthenticationConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootApplication(exclude = {
    SecurityFilterAutoConfiguration.class
})
@Import({
    CustomApiKeyAuthenticationConfig.class
})
public class VirtualCardIssuanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(VirtualCardIssuanceApplication.class, args);
    }

}
