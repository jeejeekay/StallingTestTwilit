package net.minecraft.util;
public class Mth { public static final float PI=(float)Math.PI,TWO_PI=PI*2; public static final float DEG_TO_RAD=PI/180;
public static double clamp(double v,double a,double b){return v<a?a:Math.min(v,b);} public static float clamp(float v,float a,float b){return v<a?a:Math.min(v,b);} public static int clamp(int v,int a,int b){return v<a?a:Math.min(v,b);}
public static double lerp(double t,double a,double b){return a+t*(b-a);} public static float lerp(float t,float a,float b){return a+t*(b-a);}
public static int ceil(double v){return (int)Math.ceil(v);} public static int floor(double v){return (int)Math.floor(v);}
public static double wrapDegrees(double a){a%=360;if(a>=180)a-=360;if(a<-180)a+=360;return a;} public static float wrapDegrees(float a){return (float)wrapDegrees((double)a);}
public static float sin(float a){return (float)Math.sin(a);} public static float cos(float a){return (float)Math.cos(a);} public static double atan2(double a,double b){return Math.atan2(a,b);} public static double frac(double a){return a-Math.floor(a);} public static float rotLerp(float t,float a,float b){return a+t*wrapDegrees(b-a);} }
