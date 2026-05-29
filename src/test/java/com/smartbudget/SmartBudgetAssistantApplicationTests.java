package com.smartbudget;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SmartBudgetAssistantApplicationTests {

    @Test
    void applicationClassIsLoadable() {
        assertThat(SmartBudgetAssistantApplication.class).isNotNull();
    }
}
