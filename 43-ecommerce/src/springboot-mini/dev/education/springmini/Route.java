package dev.education.springmini;

import com.sun.net.httpserver.HttpExchange;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** One HTTP method and path template, such as GET /api/products/{id}, and the method that answers it. */
record Route(String verb, String template, Pattern pattern, List<String> variableNames,
        Object controller, Method method) {
    private static final Pattern VARIABLE = Pattern.compile("\\{([A-Za-z][A-Za-z0-9]*)}");

    /** Turns the template into a regular expression in which each {name} matches one path segment. */
    static Route of(String verb, String template, Object controller, Method method) {
        if (method.getReturnType() != HttpResponse.class) {
            throw new IllegalArgumentException("Route must return HttpResponse: " + method);
        }
        List<String> names = new ArrayList<>();
        StringBuilder regex = new StringBuilder("^");
        Matcher variables = VARIABLE.matcher(template);
        int previous = 0;
        while (variables.find()) {
            regex.append(Pattern.quote(template.substring(previous, variables.start()))).append("([^/]+)");
            names.add(variables.group(1));
            previous = variables.end();
        }
        regex.append(Pattern.quote(template.substring(previous))).append('$');
        return new Route(verb, template, Pattern.compile(regex.toString()), List.copyOf(names), controller, method);
    }

    /** The values of the path variables if this route answers the request, otherwise null. */
    Map<String, String> match(String requestVerb, String path) {
        if (!verb.equals(requestVerb)) {
            return null;
        }
        Matcher matcher = pattern.matcher(path);
        if (!matcher.matches()) {
            return null;
        }
        Map<String, String> variables = new LinkedHashMap<>();
        for (int index = 0; index < variableNames.size(); index++) {
            variables.put(variableNames.get(index), URLDecoder.decode(matcher.group(index + 1), StandardCharsets.UTF_8));
        }
        return variables;
    }

    /** Fills the parameters of the controller method from the request and calls it. */
    HttpResponse invoke(HttpExchange exchange, Map<String, String> variables) {
        Request request = new Request(exchange);
        request.pathVariables(variables);
        Object[] arguments = Arrays.stream(method.getParameters())
                .map(parameter -> bind(parameter, request, exchange.getRequestMethod())).toArray();
        try {
            HttpResponse response = (HttpResponse) method.invoke(controller, arguments);
            ResponseStatus status = method.getAnnotation(ResponseStatus.class);
            return status == null ? response : new HttpResponse(status.value(), response.contentType(), response.body());
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Cannot invoke " + method, exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Controller failed: " + method, cause);
        }
    }

    /** The annotation of a parameter says where its value comes from; its type says what to convert to. */
    private static Object bind(Parameter parameter, Request request, String verb) {
        if (parameter.getType() == Request.class || parameter.isAnnotationPresent(ModelAttribute.class)) {
            return request;
        }
        PathVariable path = parameter.getAnnotation(PathVariable.class);
        if (path != null) {
            return convert(request.pathVariable(path.value()), parameter.getType());
        }
        RequestParam value = parameter.getAnnotation(RequestParam.class);
        if (value != null) {
            String text = verb.equals("GET")
                    ? request.queryValue(value.value(), value.required(), value.defaultValue())
                    : request.formValue(value.value(), value.required(), value.defaultValue());
            return convert(text, parameter.getType());
        }
        if (parameter.isAnnotationPresent(RequestBody.class) && parameter.getType() == String.class) {
            return request.body();
        }
        throw new IllegalArgumentException("Cannot bind controller parameter " + parameter);
    }

    private static Object convert(String value, Class<?> target) {
        if (target == String.class) {
            return value;
        }
        if (target == long.class || target == Long.class) {
            return Long.valueOf(value);
        }
        if (target == int.class || target == Integer.class) {
            return Integer.valueOf(value);
        }
        if (target == boolean.class || target == Boolean.class) {
            return Boolean.valueOf(value);
        }
        if (target == BigDecimal.class) {
            return new BigDecimal(value);
        }
        if (target.isEnum()) {
            return enumValue(target, value);
        }
        throw new IllegalArgumentException("No request conversion for " + target.getName());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String value) {
        return Enum.valueOf((Class<? extends Enum>) type, value);
    }
}
