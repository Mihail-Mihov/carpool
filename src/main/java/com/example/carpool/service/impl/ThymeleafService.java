package com.example.carpool.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Service
public class ThymeleafService {

    private final TemplateEngine templateEngine;

    public ThymeleafService(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String renderFragment(String fragmentName, Map<String, Object> model) {
        Context context = new Context(); // без locale
        if (model != null) {
            model.forEach(context::setVariable);
        }
        return templateEngine.process(fragmentName, context);
    }
}
