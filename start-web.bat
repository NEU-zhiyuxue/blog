@echo off
cd /d %~dp0web
if not exist node_modules npm install
npm run dev
