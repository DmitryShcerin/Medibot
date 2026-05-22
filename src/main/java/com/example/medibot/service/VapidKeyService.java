package com.example.medibot.service;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Utils;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.bouncycastle.jce.interfaces.ECPrivateKey;
import org.bouncycastle.jce.interfaces.ECPublicKey;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECNamedCurveParameterSpec;
import org.springframework.stereotype.Service;
import java.security.*;
import java.util.Base64;

@Service
@Slf4j
public class VapidKeyService {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    @Getter
    private String publicKeyBase64;

    @Getter
    private String privateKeyBase64;

    @PostConstruct
    public void init() {
        try {
            ECNamedCurveParameterSpec ecSpec = ECNamedCurveTable.getParameterSpec("prime256v1");
            KeyPairGenerator generator = KeyPairGenerator.getInstance("ECDH", "BC");
            generator.initialize(ecSpec, new SecureRandom());
            KeyPair keyPair = generator.generateKeyPair();

            publicKeyBase64 = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(Utils.encode((ECPublicKey) keyPair.getPublic()));
            privateKeyBase64 = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(Utils.encode((ECPrivateKey) keyPair.getPrivate()));
            log.info("VAPID keys generated");
        } catch (Exception e) {
            log.error("Failed to generate VAPID keys", e);
            throw new RuntimeException(e);
        }
    }
}
