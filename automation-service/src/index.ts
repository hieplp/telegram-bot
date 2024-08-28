import dotenv from "dotenv";
import express from "express";
import logger from "./util/logger";
import puppeteer from "puppeteer";

dotenv.config();

const app = express();
const port = process.env.PORT;

app.get('/', (req, res) => {
    res.send('Express + TypeScript Server');
});

app.get("/test", async (req, res) => {
    logger.info("GET /profile");

    const browser = await puppeteer.launch();


    res.send("GET /profile");
});

app.listen(port, () => {
    logger.info(`Server is running at http://localhost:${port}`);
});
