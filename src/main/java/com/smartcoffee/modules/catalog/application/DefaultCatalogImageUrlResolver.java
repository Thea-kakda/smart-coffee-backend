package com.smartcoffee.modules.catalog.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DefaultCatalogImageUrlResolver implements CatalogImageUrlResolver {
    private final String baseUrl;

    public DefaultCatalogImageUrlResolver(@Value("${app.catalog.public-image-base-url:}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String resolvePublic(String key) {
        if (key == null || key.isBlank())
            return null;
        if (baseUrl.isBlank())
            return key;
        return baseUrl.replaceAll("/+$", "") + "/" + key.replaceAll("^/+", "");
    }
}
