@echo off
cd /d %~dp0server
set SERVER_ADDRESS=0.0.0.0
java -jar target\tech-blog-server-1.0.0.jar
