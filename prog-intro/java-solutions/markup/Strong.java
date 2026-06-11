package markup;

import java.util.List;

public class Strong extends Abstract {
    public Strong(List<MarkupElement> elements) {
        super(elements, "__", "__", "#strong[", "]");
    }
}
