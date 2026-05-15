FROM node:20-alpine AS build
WORKDIR /app
COPY package.json ./
RUN npm install
COPY public ./public
COPY src ./src
ARG REACT_APP_API_URL=http://localhost:8080
ARG REACT_APP_WS_URL=ws://localhost:8081/ws/prices
ARG REACT_APP_ACCOUNT_ID=a1111111-1111-1111-1111-111111111111
ENV REACT_APP_API_URL=$REACT_APP_API_URL
ENV REACT_APP_WS_URL=$REACT_APP_WS_URL
ENV REACT_APP_ACCOUNT_ID=$REACT_APP_ACCOUNT_ID
RUN npm run build

FROM node:20-alpine
WORKDIR /app
RUN npm install -g serve
COPY --from=build /app/build ./build
EXPOSE 3000
CMD ["serve", "-s", "build", "-l", "3000"]
