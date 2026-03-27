package com.amparee.duplicatecontact;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

class DuplicateContactServiceApplicationTests {

    @Test
    void applicationClassHasSpringBootAnnotation() {
        SpringBootApplication annotation = DuplicateContactServiceApplication.class
                .getAnnotation(SpringBootApplication.class);

        org.junit.jupiter.api.Assertions.assertNotNull(annotation);
    }
}
