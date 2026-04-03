package cn.tdvb.api;

import cn.tdvb.security.RsaCryptoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class CryptoController {

    private final RsaCryptoService rsaCryptoService;

    public CryptoController(RsaCryptoService rsaCryptoService) {
        this.rsaCryptoService = rsaCryptoService;
    }

    @GetMapping("/public-key")
    public PublicKeyResponse getPublicKey() {
        return new PublicKeyResponse(rsaCryptoService.getPublicKeyBase64(), rsaCryptoService.getPublicKeyPem());
    }
}
