package markup;

import java.util.List;

public abstract class Abstract implements MarkupElement {
    protected final List<MarkupElement> elements;
    private final String markdownPrefix;
    private final String typstPrefix;
    private final String typstSuffix;

    public Abstract(List<MarkupElement> elements, String markdownPrefix, String markdownSuffix, String typstPrefix, String typstSuffix) {
        this.elements = elements;
        this.markdownPrefix = markdownPrefix;
        this.typstPrefix = typstPrefix;
        this.typstSuffix = typstSuffix;
    }

    @Override
    public void toMarkdown(StringBuilder sb) {
        sb.append(markdownPrefix);
        for (MarkupElement element : elements) {
            element.toMarkdown(sb);
        }
        sb.append(markdownPrefix);
    }

    @Override
    public void toTypst(StringBuilder sb) {
        sb.append(typstPrefix);
        for (MarkupElement element : elements) {
            element.toTypst(sb);
        }
        sb.append(typstSuffix);
    }
}
