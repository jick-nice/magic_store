package com.magicstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;

@Configuration
public class AlipayConfig {
    // 支付宝网关（沙箱环境）
    public static final String URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    // 商户APP_ID
    public static final String APP_ID = "9021000134682696";
    // 商户PID
    public static final String PID = "2088721030837696";
    // 商户私钥
    public static final String APP_PRIVATE_KEY = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCJUOUgIroLH4/t76Nu6ZnJ+WY0BdGS6bGamqQZA74hLVQnotYX33Jh5JCsHYRUdfY0uO0q4k9Llxl2nda63RRWWoEH8/rL/DlloXFe37d6MsWYGRKMIyDEOeGYgz+svNYs6ROVDA00RhUYjWB4CiZqSD8qYSxOyocWndHZPUSRiEV8Zy+LgDJLOTStXBcsoBSsW/N+6N1bXYq044ww+I3ap+gQfoa1qLvXu62uIPY/JAJdT+PzDKYtL1nLVx6gwwWsgbH5dJfYp4w8uJT/B6HFNt+5h7xtR+XYYCh0gEMuyQ763pykRptZaEyg0FBga8esNxIkw7EncQDbdlh0j8yVAgMBAAECggEAQJcPn8UV8+N9xTMCkkpJb6rjezb9dHh+dTWmWKndBigXPKmowQP2/rsPnhYoR75Q+E3AKXrYR7skXBo0hiM1zMS3ivElmEvlB7wf4ruix1UYgsnQYqCnagW76wxZqDwPFoLwFhzcHSmWBL2DkhNcLIQdSib5O3qifm3v5pqeJUHcgHGdMDH99O4zNbjXLnVGumVZ0zJNQMMU/RIX3FleRn4uDzy/bemI+b7xwg56cVMgwX8xIJI5Ddp1539SfE3NqNw809gLGqxk4+s89k/tpjitiVTU4uLaqFQ3KUV9RVI8D2NDH6WNHe4iO2/VOB/iRylqeBI9DI6qzXv4dVbegQKBgQDc9cYjb8S8fax20dbFZKMQODmRgbF6L9quztStZpFIln6X14C2mfygyjjzbEMMhq59+xMk0zfSLXHgusAUkIUqB0WvggmoeYGbk+p1GNhoZ0lFjr3NjSfENTujDcvaEVP8aoqRgCxXDQKF7KCi5foLTZ9zLrxXZ+u02zIW+JpGYQKBgQCfF3T+1udhhBIxOzZJhi4vrkoXtb9ga7Fy413lRdA1TEvBZmKMVJDrAEprY+vX96R+lyMFy/y1gSsZ9oulU2Wgy35hjSBjBW55cm9lr1FyZny9L89WZGzZ73xz0RQsK6uWeWFq7MGk5CzW/guMS1L/c78DBm6ua+wtXWTmoaRKtQKBgQCYOKVIsm4poLaYoNVB5aPEv8dBK8T1tVQFS64Oy3NZO3x45Njic1EsAESdxj6muX4qgjbdDroNDIvAU0eSo0FqA9qJH5/BtfuJD6zdAMHNoyJCTiUKH61+qWGtYgrG71sZsNhHhrKFQgwz8SF1N9Q7xz0K3+6WlJw4Wy21z4yQ4QKBgBV8YoWkWn12C8rwV0WYxJYV8NXA6wbHpKCCioTTZ+o60qRdAoQ3S5chY+ubBBgXzvR1zvoScZ/FwR9xh6ydVcVglkHwgGY/LotiZB8UjWho5QHb+iGN0JGiYWl23EWW5EafQAPj08dENbYXe1HIPn5XkH2FGd+enbgGvADV5c1dAoGAERDEgo0IXopvgHKsq63wX4oLsF3cR0HYoKclmDLY8HquLQAHnYmcOJ0aM7z8LQJh1fk7VRvKHBfIlCqnO18LXlXnudLhpGLIgrVsjojZgHbUSiUvJBJFpJGCpe4sbxHjzMW9R0sDUiVpRgowUrPvvy8QR7LJnm3yg70vpT1PUzU=";
    // 支付宝公钥
    public static final String ALIPAY_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAmP1MP17eND4G0OxQrIJihd/kqPj05jKJ2LqNyTxyRs/sjkyH51u12fliiysZYwIIOlJCOLy2z1Ek6zkhWxjKmh0S5+d5aVlhIRLgsrRy/EPBHt6X3Na36C1LY7pzhXhDGe4cIFkRbwVwY7rVshTFLx+IMZnPv3h7Fiy2dhTsLMlLzYX0woZTYkGUEw1lqOHLx/uInJD/Fk9qu7N3znjzrF6E5kH9E2LdPIsMXDEEj2zAEgR0yK6R41HP/n32D/+NI1i/qiMOZjY3/hKNAkKYMy6AUBtHzhh14L013OICsUzw+e5Qo0YpmB/uQwEVLfgHrFY31xP7yZCLAU9Vi55naQIDAQAB";
    // 接口加密方式
    public static final String SIGN_TYPE = "RSA2";
    // 字符编码格式
    public static final String CHARSET = "UTF-8";
    // 返回格式
    public static final String FORMAT = "json";

    // 支付成功后的异步回调地址（后端接口）
    public static final String NOTIFY_URL = "https://b87c-220-197-236-233.ngrok-free.app/api/pay/notify";

    // 支付成功后的同步跳转地址（前端页面）
    public static final String RETURN_URL = "http://localhost:8080/pay/success";

    @Bean
    public AlipayClient alipayClient() {
        return new DefaultAlipayClient(URL, APP_ID, APP_PRIVATE_KEY, FORMAT,
                CHARSET, ALIPAY_PUBLIC_KEY, SIGN_TYPE);
    }
}