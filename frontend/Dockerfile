# Stage 1: build the Angular application
FROM node:22-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npx ng build --configuration production

# Stage 2: serve the static files with Nginx
FROM nginx:1.27-alpine
LABEL org.opencontainers.image.source="https://github.com/AbdelaliSaadali/abdelali-saadali-examen-sd-enset"
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 80
