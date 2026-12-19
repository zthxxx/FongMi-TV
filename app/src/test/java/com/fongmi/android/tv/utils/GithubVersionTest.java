package com.fongmi.android.tv.utils;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GithubVersionTest {

    @Test
    public void parsesUpstreamAndForkSemVerTags() {
        assertArrayEquals(new int[]{5, 9, 3, 0}, Github.version("5.9.3"));
        assertArrayEquals(new int[]{5, 9, 3, 0}, Github.version("v5.9.3"));
        assertArrayEquals(new int[]{5, 9, 3, 1}, Github.version("5.9.3-zthxxx.1"));
        assertArrayEquals(new int[]{5, 9, 3, 12}, Github.version("v5.9.3-zthxxx.12"));
        assertNull(Github.version("v5.9.3-rc.1"));
        assertNull(Github.version("v5.9.3-zthxxx."));
        assertNull(Github.version("v5.9-zthxxx.1"));
    }

    @Test
    public void comparesForkRevisionsAndUpstreamBumps() {
        int[] v1 = Github.version("5.9.3-zthxxx.1");
        int[] v2 = Github.version("5.9.3-zthxxx.2");
        int[] v10 = Github.version("5.9.3-zthxxx.10");
        int[] nextUpstream = Github.version("5.9.7-zthxxx.1");

        assertTrue(Github.isNewer(v2, v1));
        assertTrue(Github.isNewer(v10, v2));
        assertTrue(Github.isNewer(nextUpstream, v10));
        assertFalse(Github.isNewer(v1, v1));
        assertFalse(Github.isNewer(v1, v2));
    }
}
