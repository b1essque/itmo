package ru.itmo.web.hw4.util;

import ru.itmo.web.hw4.model.Post;
import ru.itmo.web.hw4.model.User;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class DataUtil {
    private static final List<User> USERS = Arrays.asList(
            new User(1, "MikeMirzayanov", "Mike Mirzayanov", User.Color.RED),
            new User(6, "pashka", "Pavel Mavrin", User.Color.GREEN),
            new User(9, "geranazavr555", "Georgiy Nazarov", User.Color.BLUE),
            new User(11, "tourist", "Gennady Korotkevich", User.Color.GREEN)
    );

    private static final List<Post> POSTS = Arrays.asList(
            new Post(100, "Codeforces Round 1066 (Div. 2)", "Codeforces Round 10043 (Div. 1)\", \"We're glad to invite you to take part in Codeforces Round 10043 (Div. 1), which will start on Sunday, November 2, 2025 at 8:35 p.m.. You will be given 6 problems and 3 hours to solve them. Please read the guide for interactive problems\n" +
                    "We would like to thank MikeMirzayanov for creating codeforces.\n", 6),
            new Post(101, "Name", "tourist\n", 11),
            new Post(102, "Test long messages", "Lorem ipsum dolor sit amet, consectetur adipisicing elit. Alias debitis dolore dolorum facere hic nisi perferendis rerum sed. Accusamus, delectus ducimus facere fuga illum quaerat ratione voluptatibus! Autem cum, cupiditate dolor dolore, earum excepturi, illum iure molestias nostrum odio perferendis porro quasi qui quo recusandae repellendus similique sint vel. Ab accusantium adipisci debitis distinctio dolorum, eligendi error est fugit inventore labore laudantium nam nesciunt nihil nobis non nulla odio praesentium quae quia quibusdam quidem quod rem repudiandae saepe, sit totam vel voluptatem. ", 9),
            new Post(103, "Test", "Checking the platform", 1)
    );

    public static void addData(HttpServletRequest request, Map<String, Object> data) {
        data.put("users", USERS);
        data.put("posts", POSTS);

        for (User user : USERS) {
            if (Long.toString(user.getId()).equals(request.getParameter("logged_user_id"))) {
                data.put("user", user);
            }
        }
        data.put("link", request.getRequestURI());
    }
}