package com.security_demo.config;

//public class CustomFilter extends OncePerRequestFilter {
//    @Override
//    protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response, jakarta.servlet.FilterChain filterChain) throws ServletException, IOException {
//        Arrays.stream(request.getCookies()).filter(cookie -> cookie.getName().equals("myCookie"))
//                .findFirst()
//                .ifPresent(cookie -> {
//                    // Custom logic with the cookie
//                    System.out.println("Cookie Value: " + cookie.getValue());
//                });
//    }
//
//    public UriSpec apply(GatewayFilterSpec gatewayFilterSpec) {
//        // Apply custom filter logic here
//        return gatewayFilterSpec;
//    }
//}
