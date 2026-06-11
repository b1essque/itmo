<#import "./common.ftlh" as c>

<@c.page>
    <#assign p = ""/>
    <#if post_id?? && post_id?is_number>
        <#assign p = c.findBy(posts, "id", post_id)!/>
    </#if>
    <#if p?has_content>
        <@c.displayPost p false/>
    <#else>
        <div class="status-code">404</div>
        <div class="info">User posts not found</div>
    </#if>
</@c.page>