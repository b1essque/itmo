<#import "/spring.ftl" as spring>
<#import "commons.ftlh" as c>

<@c.page>
    <div class="users datatable">
        <div class="caption">User</div>
        <table>
            <thead>
            <tr>
                <th>Id</th>
                <th>Login</th>
                <th>Created <img src="<@spring.url '/img/date_16x16.png'/>" alt="Date" title="Date"/></th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <#if users?size==0>
                <tr class="noData">
                    <td colspan="4">
                        No data
                    </td>
                </tr>
            <#else>
                <#list users as listUser>
                    <tr>
                        <td class="id">${listUser.id}</td>
                        <td class="login">${listUser.login}</td>
                        <td class="creationTime">${listUser.creationTime}</td>
                        <td>
                            <#if user?? && user.admin>
                                <form method="post" action="<@spring.url '/users/all'/>" style="display: inline;">
                                    <input type="hidden" name="userId" value="${listUser.id}"/>
                                    <input type="hidden" name="disabled" value="${(!listUser.disabled)?c}"/>
                                    <input type="submit" value="${listUser.disabled?string('Enable', 'Disable')}"/>
                                </form>
                            </#if>
                        </td>
                    </tr>
                </#list>
            </#if>
            </tbody>
        </table>
    </div>
</@c.page>