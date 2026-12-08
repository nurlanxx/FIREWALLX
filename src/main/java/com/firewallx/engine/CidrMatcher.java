package com.firewallx.engine;
import java.net.*;
public final class CidrMatcher {
 private CidrMatcher(){}
 public static boolean matches(String address,String range){ if(range==null||range.equalsIgnoreCase("ANY"))return true; try { String[] p=range.split("/",-1); byte[] a=ipv4(address), n=ipv4(p[0]); int bits=p.length==1?32:Integer.parseInt(p[1]); if(bits<0||bits>32||a.length!=n.length)return false; int full=bits/8, rem=bits%8; for(int i=0;i<full;i++)if(a[i]!=n[i])return false; if(rem>0&&((a[full]&0xff)>>(8-rem))!=((n[full]&0xff)>>(8-rem)))return false; return true; }catch(Exception e){return false;} }
 public static boolean valid(String value){if(value==null||value.equalsIgnoreCase("ANY"))return true; String[] p=value.split("/",-1); try {ipv4(p[0]); return p.length==1||(p.length==2&&Integer.parseInt(p[1])>=0&&Integer.parseInt(p[1])<=32);}catch(Exception e){return false;} }
 private static byte[] ipv4(String s)throws Exception { if(!s.matches("(?:[0-9]{1,3}\\.){3}[0-9]{1,3}"))throw new IllegalArgumentException(); byte[] b=InetAddress.getByName(s).getAddress(); if(b.length!=4)throw new IllegalArgumentException(); for(String x:s.split("\\."))if(Integer.parseInt(x)>255)throw new IllegalArgumentException(); return b; }
}
