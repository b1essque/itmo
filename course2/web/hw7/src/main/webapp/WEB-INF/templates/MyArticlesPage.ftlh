<#import "commons.ftlh" as c>
<#-- @ftlvariable name="articles" type="java.util.List<ru.itmo.wp.model.domain.Article>" -->

<@c.page>
    <div class="datatable">
        <div class="caption">My Articles</div>
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <#if articles?size == 0>
                <tr class="noData">
                    <td colspan="3">You don't have any articles yet. <a href="/article">Create your first article</a></td>
                </tr>
            <#else>
                <#list articles as article>
                    <tr data-article-id="${article.id}">
                        <td>${article.id}</td>
                        <td>${article.title}</td>
                        <td>
                            <button class="toggle-hidden"
                                    data-article-id="${article.id}"
                                    data-hidden="${article.hidden?c}">
                                ${article.hidden?string("Show", "Hide")}
                            </button>
                        </td>
                    </tr>
                </#list>
            </#if>
            </tbody>
        </table>
    </div>

    <script>
        $(function () {
            $(".toggle-hidden").click(function () {
                const $button = $(this);
                const articleId = $button.data("article-id");
                const currentHidden = $button.data("hidden") === true || $button.data("hidden") === "true";
                const newHidden = !currentHidden;

                ajax({
                    data: {
                        action: "setHidden",
                        id: String(articleId),
                        hidden: String(newHidden)
                    },
                    success: function (response) {
                        if (response["success"]) {
                            $button.data("hidden", newHidden);
                            $button.text(newHidden ? "Show" : "Hide");
                        } else if (response["error"]) {
                            alert(response["error"]);
                        }
                    },
                    error: function(xhr, status, error) {
                        alert("Error: " + error);
                    }
                });
            });
        });
    </script>
</@c.page>