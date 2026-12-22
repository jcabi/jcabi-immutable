/*
 * SPDX-FileCopyrightText: Copyright (c) 2012-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.jcabi.immutable;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link ArrayComparator}.
 *
 * @since 1.5
 */
final class ArrayComparatorTest {

    @Test
    void reverseComparatorCanCompare() {
        MatcherAssert.assertThat(
            new ArrayComparator.Reverse<Integer>().compare(1, 2),
            Matchers.greaterThan(0)
        );
    }

    @Test
    void neutralComparatorFindsItemEqualToItself() {
        MatcherAssert.assertThat(
            "Neutral comparator must treat an item as equivalent to itself",
            new ArrayComparator.Neutral<String>().compare("a", "a"),
            Matchers.equalTo(0)
        );
    }

    @Test
    void neutralComparatorIsSymmetric() {
        final ArrayComparator<String> cmp = new ArrayComparator.Neutral<>();
        MatcherAssert.assertThat(
            "Neutral comparator must give opposite signs for swapped items",
            Integer.signum(cmp.compare("a", "b")),
            Matchers.equalTo(-Integer.signum(cmp.compare("b", "a")))
        );
    }
}
