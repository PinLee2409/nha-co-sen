/** @type {import('next').NextConfig} */
const nextConfig = {
  // Chuyển /api sang gateway để trình duyệt không bị chặn CORS
  rewrites() {
    const gateway = process.env.GATEWAY_URL || "http://localhost:8080";
    return [{ source: "/api/:path*", destination: `${gateway}/api/:path*` }];
  },
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
