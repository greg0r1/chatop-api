package com.openclassrooms.chatop.routes;

/**
 * Route paths of the API, shared by the controllers and the security configuration
 * so that each path is written in a single place.
 */
public final class ApiRoutes {
    private ApiRoutes() {
    }

    /**
     * Authentication routes.
     */
    public static final class Auth {
        private static final String BASE = "/api/auth";
        public static final String REGISTER = BASE + "/register";
        public static final String LOGIN = BASE + "/login";
        public static final String ME = BASE + "/me";

        private Auth() {
        }
    }

    /**
     * Paths that are not API routes but must stay reachable without authentication.
     */
    public static final class Public {
        public static final String ERROR = "/error";
        public static final String SWAGGER_UI_HTML = "/swagger-ui.html";
        public static final String SWAGGER_UI = "/swagger-ui/**";
        public static final String API_DOCS = "/v3/api-docs/**";

        private Public() {
        }
    }

    /**
     * Public path of the uploaded pictures.
     */
    public static final class Uploads {
        public static final String ROOT = "/uploads";

        private Uploads() {
        }
    }

    /**
     * Rental routes.
     */
    public static final class Rentals {
        private static final String BASE = "/api/rentals";
        public static final String ROOT = BASE;               // GET (list) and POST
        public static final String BY_ID = BASE + "/{id}";    // GET (detail) and PUT

        private Rentals() {
        }
    }

    /**
     * User routes.
     */
    public static final class Users {
        public static final String BY_ID = "/api/user/{id}";

        private Users() {
        }
    }

    /**
     * Message routes.
     */
    public static final class Messages {
        public static final String ROOT = "/api/messages";

        private Messages() {
        }
    }
}
