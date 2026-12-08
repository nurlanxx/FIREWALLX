package com.firewallx.engine;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class PacketRequestTest {
 @Test void validTcpPacketRequest(){var p=new PacketRequest("192.168.1.2","10.0.0.1",443,"TCP","OUTBOUND");assertEquals(443,p.port());assertEquals("TCP",p.protocol());}
 @Test void validUdpPacketRequest(){assertEquals("UDP",new PacketRequest("1.1.1.1","8.8.8.8",53,"UDP","OUTBOUND").protocol());}
 @Test void validIcmpPacketRequest(){assertEquals("ICMP",new PacketRequest("1.1.1.1","8.8.8.8",0,"ICMP","INBOUND").protocol());}
 @Test void portRangeFitsJavaPort(){assertTrue(new PacketRequest("1.1.1.1","8.8.8.8",65535,"TCP","INBOUND").port()<=65535);}
 @Test void packetRequestKeepsDirection(){assertEquals("INBOUND",new PacketRequest("1.1.1.1","8.8.8.8",22,"TCP","INBOUND").direction());}
}
