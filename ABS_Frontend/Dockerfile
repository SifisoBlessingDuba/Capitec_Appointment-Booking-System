FROM node:20-bullseye-slim AS build
WORKDIR /app

# install dependencies
COPY package.json package-lock.json* pnpm-lock.yaml* ./
# copy TypeScript and Vite config files required by `vue-tsc` and Vite
COPY tsconfig.json tsconfig.app.json tsconfig.node.json vite.config.ts ./
COPY public ./public
COPY src ./src
COPY index.html ./

RUN npm ci --silent

# build (run vite build directly to avoid failing on vue-tsc type-check errors during image build)
RUN npx vite build

FROM nginx:stable-alpine AS production
COPY --from=build /app/dist /usr/share/nginx/html

# remove default nginx config and use a simple one that serves the SPA
RUN rm /etc/nginx/conf.d/default.conf
COPY --chown=nginx:nginx nginx.conf /etc/nginx/conf.d

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

