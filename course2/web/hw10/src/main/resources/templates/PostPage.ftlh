<#-- @ftlvariable name="post" type="ru.itmo.wp.domain.Post" -->
<#-- @ftlvariable name="comment" type="ru.itmo.wp.domain.Comment" -->
<#import "commons.ftlh" as c>
<#import "/spring.ftl" as spring/>

<@c.page>
    <article>
        <div class="title">${post.title}</div>
        <div class="information">By ${post.user.login}, ${post.creationTime}</div>
        <div class="body" style="white-space: pre-line;">${post.text}</div>
        <#if post.tags?? && post.tags?size gt 0>
            <div class="tags">
                <#list post.tags as tag>
                    <span class="tag">${tag.name}</span>
                </#list>
            </div>
        </#if>
        <div class="footer">
            <div class="left">
                <img src="<@spring.url '/img/voteup.png'/>" title="Vote Up" alt="Vote Up"/>
                <span class="positive-score">+173</span>
                <img src="<@spring.url '/img/votedown.png'/>" title="Vote Down" alt="Vote Down"/>
            </div>
            <div class="right">
                <img src="<@spring.url '/img/date_16x16.png'/>" title="Publish Time" alt="Publish Time"/>
                ${post.creationTime}
                <img src="<@spring.url '/img/comments_16x16.png'/>" title="Comments" alt="Comments"/>
                <a href="#">${post.comments?size}</a>
            </div>
        </div>
    </article>

    <#if post.comments?? && post.comments?size gt 0>
        <div class="comments">
            <#list post.comments as comment>
                <div class="comment">
                    <div class="comment-header">
                        <strong>${comment.user.login}</strong>
                        <span class="comment-time">${comment.creationTime}</span>
                    </div>
                    <div class="comment-body" style="white-space: pre-line;">${comment.text}</div>
                </div>
            </#list>
        </div>
    </#if>

    <#if user??>
        <div class="form">
            <div class="header">Add comment</div>
            <div class="body">
                <form method="post" action="/post/${post.id}">
                    <@spring.bind "comment"/>
                    <div class="field">
                        <div class="name">
                            <label for="text">Text</label>
                        </div>
                        <div class="value">
                            <textarea id="text" name="text" rows="5" required></textarea>
                        </div>
                        <@c.error "comment.text"/>
                    </div>
                    <div class="button-field">
                        <input type="submit" value="Add comment">
                    </div>
                </form>
            </div>
        </div>
    </#if>
</@c.page>