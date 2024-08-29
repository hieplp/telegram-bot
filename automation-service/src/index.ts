import dotenv from "dotenv";
import express from "express";
import logger from "./util/logger";
import puppeteer from "puppeteer";
import GpmService from "./service/gpm.service";
import TelegramService from "./service/telegram.service";

dotenv.config();

const app = express();
const port = process.env.PORT;

app.get('/', (req, res) => {
    res.send('Express + TypeScript Server');
});

app.get("/query_id", async (req, res) => {
    logger.info("GET /profile");

    const profile = await GpmService.openProfile("052598d5-5e37-4edb-882b-43b3f25b6c3c");

    if (!profile) {
        res.send("Profile not found");
        return;
    }

    //  Wait for the browser to open
    await new Promise(resolve => setTimeout(resolve, 5000));

    //
    // const url = "https://t.me/MatchQuestBot/start?startapp=ff89eb104ee4546108bd876b8f340c2e";
    const url = "https://t.me/blum/app?startapp=ref_lSrraJwTWU";

    // Get the browser information
    GpmService.getBrowser(profile.remoteDebuggingAddress)
        .then(data => {
            logger.info(`Get browser: ${profile.remoteDebuggingAddress} response: ${JSON.stringify(data)}`);
            // Connect to the browser
            puppeteer.connect({
                browserWSEndpoint: data.webSocketDebuggerUrl,
            })
                .then(async browser => {
                    const query = await TelegramService.getQueryId(browser, url);
                    logger.info(`Query: ${query}`);
                    res.send(query);
                })
                .catch(error => logger.error(error));
        })
        .catch(error => logger.error(error));
});

app.listen(port, () => {
    logger.info(`Server is running at http://localhost:${port}`);
});
