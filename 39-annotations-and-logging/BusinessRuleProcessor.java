import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.FilerException;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

/** Validates business-rule methods and generates a compile-time rule index. */
@SupportedAnnotationTypes({"BusinessRule", "BusinessRules", "StoreComponent"})
@SupportedSourceVersion(SourceVersion.RELEASE_21)
public final class BusinessRuleProcessor extends AbstractProcessor {
    private boolean generated;

    @Override
    public boolean process(
            Set<? extends TypeElement> annotations, RoundEnvironment roundEnvironment) {
        if (generated || roundEnvironment.processingOver()) {
            return true;
        }

        List<String> entries = new ArrayList<>();
        List<Element> origins = new ArrayList<>();
        for (Element root : roundEnvironment.getRootElements()) {
            collectRules(root, entries, origins);
        }
        if (entries.isEmpty()) {
            return true;
        }

        writeIndex(entries, origins);
        generated = true;
        return true;
    }

    private void collectRules(
            Element element, List<String> entries, List<Element> origins) {
        for (AnnotationMirror mirror : element.getAnnotationMirrors()) {
            String name = mirror.getAnnotationType().asElement().getSimpleName().toString();
            if (name.equals("BusinessRule")) {
                addRule(element, mirror, entries, origins);
            } else if (name.equals("BusinessRules")) {
                annotationArray(mirror).forEach(
                        repeated -> addRule(element, repeated, entries, origins));
            }
        }
        element.getEnclosedElements().forEach(
                enclosed -> collectRules(enclosed, entries, origins));
    }

    private void addRule(
            Element element,
            AnnotationMirror mirror,
            List<String> entries,
            List<Element> origins) {
        if (element.getKind() != ElementKind.METHOD) {
            error(element, "@BusinessRule is only supported on methods");
            return;
        }

        ExecutableElement method = (ExecutableElement) element;
        if (method.getModifiers().contains(Modifier.PRIVATE)) {
            error(method, "Business-rule methods must not be private");
            return;
        }
        if (method.getParameters().size() != 1) {
            error(method, "Business-rule methods must declare exactly one parameter");
            return;
        }

        String owner = method.getEnclosingElement().getSimpleName().toString();
        String value = elementValue(mirror, "value");
        String severity = elementValue(mirror, "severity");
        entries.add(owner + "#" + method.getSimpleName() + ":" + value + ":" + severity);
        origins.add(method);
        processingEnv.getMessager().printMessage(
                Diagnostic.Kind.NOTE, "Indexed business rule " + value, method);
    }

    private List<AnnotationMirror> annotationArray(AnnotationMirror container) {
        for (var entry : processingEnv.getElementUtils()
                .getElementValuesWithDefaults(container).entrySet()) {
            if (entry.getKey().getSimpleName().contentEquals("value")) {
                @SuppressWarnings("unchecked")
                List<? extends AnnotationValue> values =
                        (List<? extends AnnotationValue>) entry.getValue().getValue();
                return values.stream()
                        .map(value -> (AnnotationMirror) value.getValue())
                        .toList();
            }
        }
        return List.of();
    }

    private String elementValue(AnnotationMirror mirror, String elementName) {
        for (var entry : processingEnv.getElementUtils()
                .getElementValuesWithDefaults(mirror).entrySet()) {
            if (entry.getKey().getSimpleName().contentEquals(elementName)) {
                Object value = entry.getValue().getValue();
                return value instanceof Element enumConstant
                        ? enumConstant.getSimpleName().toString()
                        : value.toString();
            }
        }
        throw new IllegalArgumentException("Missing annotation element " + elementName);
    }

    private void writeIndex(List<String> entries, List<Element> origins) {
        try {
            JavaFileObject source = processingEnv.getFiler().createSourceFile(
                    "GeneratedBusinessRuleIndex", origins.toArray(Element[]::new));
            try (Writer writer = source.openWriter()) {
                writer.write("import java.util.List;\n\n");
                writer.write("public final class GeneratedBusinessRuleIndex {\n");
                writer.write("    private GeneratedBusinessRuleIndex() {\n    }\n\n");
                writer.write("    public static List<String> rules() {\n");
                writer.write("        return List.of(\n");
                for (int index = 0; index < entries.size(); index++) {
                    String suffix = index + 1 == entries.size() ? "" : ",";
                    writer.write("                \"" + entries.get(index) + "\"" + suffix + "\n");
                }
                writer.write("        );\n    }\n}\n");
            }
        } catch (FilerException exception) {
            error(null, "Could not recreate GeneratedBusinessRuleIndex: "
                    + exception.getMessage());
        } catch (IOException exception) {
            error(null, "Could not generate business-rule index: " + exception.getMessage());
        }
    }

    private void error(Element element, String message) {
        processingEnv.getMessager().printMessage(Diagnostic.Kind.ERROR, message, element);
    }
}