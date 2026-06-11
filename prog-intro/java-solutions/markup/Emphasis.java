package markup;

import java.util.List;

public class Emphasis extends Abstract {
    public Emphasis(List<MarkupElement> elements) {
        super(elements, "*", "*", "#emph[", "]");
    }
}
