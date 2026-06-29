/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  rewrites: async () => [
    { source: '/api/identity/:path*', destination: 'http://localhost:8081/:path*' },
    { source: '/api/conference/:path*', destination: 'http://localhost:8082/:path*' },
    { source: '/api/submission/:path*', destination: 'http://localhost:8083/:path*' },
    { source: '/api/review/:path*', destination: 'http://localhost:8084/:path*' },
    { source: '/api/workflow/:path*', destination: 'http://localhost:8001/:path*' },
    { source: '/api/copycheck/:path*', destination: 'http://localhost:8085/:path*' },
  ]
};

export default nextConfig;

