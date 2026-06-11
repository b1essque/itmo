<#-- @ftlvariable name="users" type="ru.itmo.wp.model.domain.User[]" -->
<#import "commons.ftlh" as c>

<@c.page>
    <div class="users datatable">
        <div class="caption">User</div>
        <table>
            <thead>
            <tr>
                <th>Id</th>
                <th>Login</th>
                <#if user?? && user.admin>
                    <th>Admin</th>
                </#if>
            </tr>
            </thead>

            <tbody>
            <template>
                <tr>
                    <td class="user-id"></td>
                    <td class="user-login"></td>
                    <#if user?? && user.admin>
                        <td class="user-admin">
                            <span class="admin-status"></span>
                            <button class="toggle-admin"></button>
                        </td>
                    </#if>
                </tr>
            </template>
            <tr class="noData">
                <td colspan="3">No data</td>
            </tr>
            </tbody>
        </table>
    </div>

    <script>
        $(function () {
            const $noData = $(".users .noData");
            $noData.find("td").text("Loading...");
            const isAdmin = ${(user?? && user.admin)?c};

            ajax({
                data: { action: "findAll" },
                success: function(response) {
                    const users = response["users"] || [];

                    if (users.length === 0) {
                        $noData.find("td").text("No data");
                        return;
                    }

                    users.forEach(function(user) {
                        $noData.hide();

                        const $tr = $($(".users template").prop("content")).clone();
                        $tr.find(".user-id").text(user["id"]);
                        $tr.find(".user-login").text(user["login"]);
                        $tr.find("tr").attr("data-user-id", user["id"]);

                        if (isAdmin) {
                            const isUserAdmin = user["admin"] === true || user["admin"] === "true" || user["admin"] === 1;
                            const $adminCell = $tr.find(".user-admin");
                            $adminCell.find(".admin-status").text(isUserAdmin ? "true" : "false");

                            const $button = $adminCell.find(".toggle-admin");
                            $button.attr("data-user-id", user["id"]);
                            $button.attr("data-admin", String(isUserAdmin));
                            $button.text(isUserAdmin ? "Disable" : "Enable");
                        }

                        $(".users tbody").append($tr);
                    });

                    $(".users tbody").on("click", "tr", function(e) {
                        if ($(e.target).hasClass("toggle-admin") || $(e.target).closest(".toggle-admin").length > 0) {
                            return;
                        }
                        const userId = $(this).attr("data-user-id");
                        if (userId) {
                            ajax({
                                data: { action: "findUser", userId: userId },
                                success: function (resp) {
                                    if (resp["user"]) {
                                        notify(resp["user"].creationTime);
                                    }
                                }
                            });
                        }
                    });

                    if (isAdmin) {
                        $(".users tbody").on("click", ".toggle-admin", function(e) {
                            e.stopPropagation();
                            const $button = $(this);
                            const userId = $button.attr("data-user-id");
                            const currentAdmin = $button.attr("data-admin") === "true";
                            const newAdmin = !currentAdmin;

                            ajax({
                                data: {
                                    action: "setAdmin",
                                    id: String(userId),
                                    admin: String(newAdmin)
                                },
                                success: function (resp) {
                                    if (resp["success"]) {
                                        $button.attr("data-admin", String(newAdmin));
                                        $button.text(newAdmin ? "Disable" : "Enable");
                                        $button.closest("tr").find(".admin-status").text(newAdmin ? "true" : "false");
                                    } else if (resp["error"]) {
                                        alert(resp["error"]);
                                    }
                                }
                            });
                        });
                    }
                }
            });
        });
    </script>
</@c.page>