package com.nanor.inventorysystem.repositories;


public class Queries {
    private Queries() {
    }

    public static final String DISABLE_OLD_REFRESH_TOKENS_FROM_USER =
              """
              UPDATE
                RefreshTokens
              SET
                available = false
              WHERE
                user.id = ?1 AND available = true
            """;

    public static final String FIND_REFRESH_TOKEN_BY_CODE_AND_AVAILABLE_TRUE =
            """
              SELECT r
              FROM RefreshTokens r
               WHERE r.token = :token
               AND r.available = true
            """;



}