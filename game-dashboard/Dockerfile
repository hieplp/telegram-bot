# Stage 1: Build the application
FROM node:18-alpine AS build

WORKDIR /app

# Install pnpm
RUN npm install -g pnpm

COPY pnpm-lock.yaml ./
COPY package.json ./
RUN pnpm install

COPY . .
RUN pnpm run build

# Stage 2: Serve the application with nginx
FROM nginx:alpine

COPY --from=build /app/dist /usr/share/nginx/html

# Create the data directory
RUN mkdir -p /usr/share/nginx/html/data

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]