package com.firewallx.engine;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class CidrMatcherTest {
 @Test void exactIpMatches(){assertTrue(CidrMatcher.matches("192.168.1.2","192.168.1.2"));}
 @Test void exactIpRejectsOtherAddress(){assertFalse(CidrMatcher.matches("192.168.1.3","192.168.1.2"));}
 @Test void cidrMatchesNetwork(){assertTrue(CidrMatcher.matches("192.168.1.99","192.168.1.0/24"));}
 @Test void cidrRejectsOutsideNetwork(){assertFalse(CidrMatcher.matches("192.168.2.1","192.168.1.0/24"));}
 @Test void zeroPrefixMatchesAll(){assertTrue(CidrMatcher.matches("10.2.3.4","0.0.0.0/0"));}
 @Test void anyMatchesAll(){assertTrue(CidrMatcher.matches("10.2.3.4","ANY"));}
 @Test void malformedIpRejects(){assertFalse(CidrMatcher.matches("999.0.0.1","10.0.0.0/8"));}
 @Test void malformedCidrRejects(){assertFalse(CidrMatcher.matches("10.2.3.4","10.0.0.0/33"));}
 @Test void validCidrRecognized(){assertTrue(CidrMatcher.valid("172.16.0.0/12"));}
 @Test void badCidrInvalid(){assertFalse(CidrMatcher.valid("172.16.0.0/45"));}
 @Test void anyValid(){assertTrue(CidrMatcher.valid("ANY"));}
 @Test void ipv6Unsupported(){assertFalse(CidrMatcher.valid("::1"));}
 @Test void boundaryPrefixMatches(){assertTrue(CidrMatcher.matches("10.127.255.1","10.0.0.0/9"));}
 @Test void boundaryPrefixRejects(){assertFalse(CidrMatcher.matches("10.128.0.1","10.0.0.0/9"));}
 @Test void hostPrefixMatchesOnlyHost(){assertFalse(CidrMatcher.matches("10.0.0.2","10.0.0.1/32"));}
 @Test void zeroAddressWorks(){assertTrue(CidrMatcher.matches("0.0.0.0","0.0.0.0/32"));}
 @Test void tooFewOctetsInvalid(){assertFalse(CidrMatcher.valid("192.168.1"));}
 @Test void nonNumericOctetInvalid(){assertFalse(CidrMatcher.valid("a.1.1.1"));}
 @Test void negativePrefixInvalid(){assertFalse(CidrMatcher.valid("10.0.0.0/-1"));}
 @Test void trailingSlashInvalid(){assertFalse(CidrMatcher.valid("10.0.0.0/"));}
}
