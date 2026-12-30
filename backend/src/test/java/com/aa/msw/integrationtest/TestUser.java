package com.aa.msw.integrationtest;

import java.util.List;

public record TestUser(String email, String password, String token, String extUserId) {
    public static final TestUser THE_ONE = new TestUser("test.user@msw.ch", "*1.test-user.1*", "tokenOfTheOne", "extUserIdOfTheOne");
    public static final TestUser ALICE = new TestUser("alice@msw.ch", "*1.alice.1*", "tokenOfAlice", "extUserIdOfAlice");
    public static final TestUser BOB = new TestUser("bob@msw.ch", "*1.bob.1*", "tokenOfBob", "extUserIdOfBob");
    public static final TestUser CAROL = new TestUser("carol@msw.ch", "*1.carol.1*", "tokenOfCarol", "extUserIdOfCarol");
    public static final TestUser DAVE = new TestUser("dave@msw.ch", "*1.dave.1*", "tokenOfDave", "extUserIdOfDave");

    public static final List<TestUser> ALL_TEST_USERS = List.of(
            THE_ONE,
            ALICE,
            BOB,
            CAROL,
            DAVE
    );
}
