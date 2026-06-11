package markup;

import java.util.List;

public class Paragraph implements MarkupElement {
    private final List<MarkupElement> elements;

    public Paragraph(List<MarkupElement> elements) {
        this.elements = elements;
    }

    @Override
    public void toMarkdown(StringBuilder sb) {
        for (MarkupElement element : elements) {
            element.toMarkdown(sb);
        }
    }

    @Override
    public void toTypst(StringBuilder sb) {
        for (MarkupElement element : elements) {
            element.toTypst(sb);
        }
    }
}
