<#-- @ftlvariable name="handle" type="java.lang.String" -->
<#import "./common.ftlh" as c>

<@c.page>
    <#if handle?has_content>
        <#assign u = c.findBy(users, "handle", handle)!/>
    <#elseif user_id?has_content && user_id?is_number>
        <#assign u = c.findBy(users, "id", user_id)!/>
    </#if>

    <#if u?has_content>
        <div class="user-page">
            <a href="#" class="user-img"><img alt="User" title="User" src="/img/user-image.jpg"></a>
            <div class="username">
                <@c.userlink u/>
            </div>
            <div class="user-info">
                <ul>
                    <li>id: ${u.id}</li>
                    <li>Handle: ${u.handle}</li>
                    <li>Name: ${u.name}</li>
                    <#assign count = c.postsCount(u)/>
                    <li>Posts: <@c.userPostslink u count/></li>
                </ul>
            </div>
        </div>
        <div class="links">
            <@userNavigation u=u step=-1 text="⟵"/>
            <@userNavigation u=u step=1 text="⟶"/>
        </div>
    <#else>
        <div class="status-code">404</div>
        <div class="info">User not found</div>
    </#if>
</@c.page>


<#macro userNavigation u step text>
    <#assign index = 0/>
    <#list users as user>
        <#if user == u>
            <#assign index = user_index + step/>
            <#if index == -1 || index == users?size>
                <span class="inactive">${text}</span>
            <#else>
                <@c.userlink users[index] text true/>
            </#if>
        </#if>
    </#list>
</#macro>
