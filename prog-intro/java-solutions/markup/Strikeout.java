package markup;

import java.util.List;

public class Strikeout extends Abstract {
    public Strikeout(List<MarkupElement> elements) {
        super(elements, "~", "~", "#strike[", "]");
    }
}
