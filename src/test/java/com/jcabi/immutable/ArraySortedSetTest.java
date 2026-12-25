/*
 * SPDX-FileCopyrightText: Copyright (c) 2012-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.jcabi.immutable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link ArraySortedSet}.
 *
 * @since 0.1
 */
final class ArraySortedSetTest {

    /**
     * Simple comparator.
     */
    private static final ArrayComparator<Integer> CMP =
        new ArrayComparator.Default<>();

    @Test
    void findsComparatorEquivalentItem() {
        MatcherAssert.assertThat(
            "Membership must use the comparator rather than equals",
            new ArraySortedSet<String>(String::compareToIgnoreCase, "alpha")
                .contains("ALPHA"),
            Matchers.is(true)
        );
    }

    @Test
    void findsAllComparatorEquivalentItems() {
        MatcherAssert.assertThat(
            "Bulk membership must use the comparator for every item",
            new ArraySortedSet<String>(String::compareToIgnoreCase, "alpha", "beta")
                .containsAll(Arrays.asList("ALPHA", "BETA")),
            Matchers.is(true)
        );
    }

    @Test
    void rejectsAbsentItemInBulkMembership() {
        MatcherAssert.assertThat(
            "Bulk membership must reject a missing comparator-equivalent item",
            new ArraySortedSet<String>(String::compareToIgnoreCase, "alpha")
                .containsAll(Arrays.asList("ALPHA", "gamma")),
            Matchers.is(false)
        );
    }

    @Test
    void containsEmptyCollection() {
        MatcherAssert.assertThat(
            "Every set must contain all elements of an empty collection",
            new ArraySortedSet<String>(String::compareToIgnoreCase)
                .containsAll(Arrays.asList()),
            Matchers.is(true)
        );
    }

    @Test
    void keepsOneOfDuplicatesWithNeutralComparator() {
        MatcherAssert.assertThat(
            "Neutral comparator must not let duplicates into the set",
            new ArraySortedSet<>(new ArrayComparator.Neutral<String>(), "a", "a"),
            Matchers.hasSize(1)
        );
    }

    @Test
    void findsItemWithNeutralComparator() {
        MatcherAssert.assertThat(
            "Neutral comparator must let the set find its own item",
            new ArraySortedSet<>(new ArrayComparator.Neutral<String>(), "a")
                .contains("a"),
            Matchers.is(true)
        );
    }

    @Test
    void removesItemWithNeutralComparator() {
        MatcherAssert.assertThat(
            "Neutral comparator must let the set remove its own item",
            new ArraySortedSet<>(new ArrayComparator.Neutral<String>(), "a", "a")
                .without("a"),
            Matchers.empty()
        );
    }

    @Test
    void worksAsNormalSortedSetContainingItem() {
        MatcherAssert.assertThat(
            "should work as sorted set",
            new ArraySortedSet<>(Arrays.asList(10, 5)),
            Matchers.hasItem(10)
        );
    }

    @Test
    void worksAsNormalSortedSetWithCorrectSize() {
        MatcherAssert.assertThat(
            "should have correct size",
            new ArraySortedSet<>(Arrays.asList(10, 5)),
            Matchers.hasSize(2)
        );
    }

    @Test
    void providesSortedFirst() {
        MatcherAssert.assertThat(
            "should return first element",
            new ArraySortedSet<>(Arrays.asList(10, 5)).first(),
            Matchers.equalTo(5)
        );
    }

    @Test
    void providesSortedLast() {
        MatcherAssert.assertThat(
            "should return last element",
            new ArraySortedSet<>(Arrays.asList(10, 5)).last(),
            Matchers.equalTo(10)
        );
    }

    @Test
    void buildsSetFluently() {
        MatcherAssert.assertThat(
            new ArraySortedSet<>(ArraySortedSetTest.CMP)
                .with(10)
                .with(5)
                .with(5)
                .with(1000)
                .without(10)
                .without(3)
                .without(1000),
            Matchers.allOf(
                Matchers.iterableWithSize(1),
                Matchers.hasItem(5)
            )
        );
    }

    @Test
    void comparesWithAnotherArraySortedSet() {
        MatcherAssert.assertThat(
            new ArraySortedSet<>(ArraySortedSetTest.CMP)
                .with(10).with(2),
            Matchers.equalTo(
                new ArraySortedSet<>(ArraySortedSetTest.CMP)
                    .with(2).with(10)
            )
        );
    }

    @Test
    void encapsulatesIterables() {
        MatcherAssert.assertThat(
            "should encapsulate iterable",
            new ArraySortedSet<>(Arrays.asList(10, 5, 7)),
            Matchers.contains(5, 7, 10)
        );
    }

    @Test
    void worksWithCustomComparator() {
        final String first = "some text that is long";
        final String second = "short text";
        MatcherAssert.assertThat(
            new ArraySortedSet<>(
                Arrays.asList(second, first),
                new ArrayComparator<String>() {
                    @Override
                    public int compare(final String left, final String right) {
                        return right.length() - left.length();
                    }
                }
            ),
            Matchers.contains(first, second)
        );
    }

    @Test
    void replacesComparator() {
        MatcherAssert.assertThat(
            "should replace comparator",
            new ArraySortedSet<>(
                new ArraySortedSet<>(
                    Arrays.asList("A short text", "B very long long text"),
                    new ArrayComparator<String>() {
                        @Override
                        public int compare(final String left,
                            final String right) {
                            return right.length() - left.length();
                        }
                    }
                ),
                new ArrayComparator.Default<>()
            ),
            Matchers.contains("A short text", "B very long long text")
        );
    }

    @Test
    void fillsTypedArrayOfSmallerSize() {
        MatcherAssert.assertThat(
            "should keep the component type of the given array",
            new ArraySortedSet<>("alpha", "beta").toArray(new String[0]),
            Matchers.arrayContaining("alpha", "beta")
        );
    }

    @Test
    void reusesTypedArrayOfLargerSize() {
        final String[] given = {"old", "old", "old", "old"};
        new ArraySortedSet<>("alpha", "beta").toArray(given);
        MatcherAssert.assertThat(
            "should put null right after the last item",
            given,
            Matchers.arrayContaining("alpha", "beta", null, "old")
        );
    }

    @Test
    void preservesSeparatorAfterEmptyFirstElement() {
        MatcherAssert.assertThat(
            "An empty first element must still be followed by a separator",
            new ArraySortedSet<>(Arrays.asList("", "a", "b")).toString(),
            Matchers.equalTo(", a, b")
        );
    }

    @Test
    void equalsEquivalentJdkSetSymmetrically() {
        final Set<String> immutable = new ArraySortedSet<>(
            Arrays.asList("alpha", "beta")
        );
        final Set<String> jdk = new HashSet<>(Arrays.asList("alpha", "beta"));
        MatcherAssert.assertThat(
            "ArraySortedSet and a JDK set must be equal both ways",
            immutable.equals(jdk) && jdk.equals(immutable),
            Matchers.equalTo(true)
        );
    }

    @Test
    void matchesJdkSetHashCode() {
        MatcherAssert.assertThat(
            "ArraySortedSet hash code must follow the Set contract",
            new ArraySortedSet<>(Arrays.asList("alpha", "beta")).hashCode(),
            Matchers.equalTo(
                new HashSet<>(Arrays.asList("alpha", "beta")).hashCode()
            )
        );
    }
}
