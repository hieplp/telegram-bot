import dotenv from "dotenv";
import express from "express";
import logger from "./util/logger";
import puppeteer from "puppeteer";
import GpmService from "./service/gpm.service";
import TelegramService from "./service/telegram.service";
import fs from "fs";
import ProfileType from "./type/profile.type";
import ThreadUtil from "./util/thread";
import PageService from "./service/page.service";
import SelectorConst from "./constant/SelectorConst";
import Strings from "./util/strings";
import GameType from "./type/game.type";

dotenv.config();

const app = express();
const port = process.env.PORT;

app.get('/', (req, res) => {
    res.send('Express + TypeScript Server');
});

const games = [
    {
        name: "Blum",
        url: "https://web.telegram.org/k/#@BlumCryptoBot",
        startBtn: SelectorConst.START_BTN
    },
    {
        name: "Match Quest",
        url: "https://web.telegram.org/k/#@MatchQuestBot",
        startBtn: "#column-center > div > div > div.bubbles.scrolled-down.has-groups > div.scrollable.scrollable-y > div.bubbles-inner.has-rights > section:nth-child(2) > div.bubbles-group.bubbles-group-last > div > div > div.reply-markup > div > a"
    },
    {
        name: "TimeFarm",
        url: "https://web.telegram.org/k/#@TimeFarmCryptoBot",
        startBtn: "#column-center > div.chats-container.tabs-container > div > div.bubbles.has-groups.scrolled-down > div.scrollable.scrollable-y > div.bubbles-inner.has-rights > section > div.bubbles-group.bubbles-group-last > div > div > div.reply-markup > div:nth-child(1) > button"
    }
] as GameType[];

app.get("/query_id/:profile_id", async (req, res) => {
    try {
        const profileId = req.params.profile_id;
        logger.info(`Get query id: ${profileId}`);

        // Open profile
        const profile = await GpmService.openProfile(profileId);

        // wait for the browser to open
        await ThreadUtil.sleep(5);

        // Get the browser information
        const gpmBrowser = await GpmService.getBrowser(profile.remoteDebuggingAddress);

        // Connect to the browser
        const browser = await puppeteer.connect({
            browserWSEndpoint: gpmBrowser.webSocketDebuggerUrl,
        });

        for (const game of games) {

            // Open a new page
            let page = await browser.newPage();

            // Close other pages except opened page
            // await PageService.closeOtherTabs(page);

            // Get the iframe source
            const iframe = await TelegramService.getFrameSrc(page, game,);

            // Get the query id
            const queryId = TelegramService.getQueryId(iframe);
            logger.info(`${game.name} - queryId: ${queryId}`);

            // Wait for next game
            await ThreadUtil.sleep(5);
        }

        // Close the browser
        await GpmService.closeProfile(profileId);

        //
        res.send({
            code: "2000",
        });
    } catch (e) {
        logger.error(e);
        res.send({code: "5000"});
    }

    // const profile = await GpmService.openProfile(req.params.profile_id);
    //
    // if (!profile) {
    //     res.send("Profile not found");
    //     return;
    // }
    //
    // //  Wait for the browser to open
    // await new Promise(resolve => setTimeout(resolve, 5000));
    //
    // //
    // // const url = "https://t.me/MatchQuestBot/start?startapp=ff89eb104ee4546108bd876b8f340c2e";
    // // const url = "https://t.me/memefi_coin_bot?start=r_3ee9fc15b1";
    // const url = "https://web.telegram.org/k/#@memefi_coin_bot";

    // Get the browser information
    // GpmService.getBrowser(profile.remoteDebuggingAddress)
    //     .then(data => {
    //         logger.info(`Get browser: ${profile.remoteDebuggingAddress} response: ${JSON.stringify(data)}`);
    //
    //         // Connect to the browser
    //         puppeteer.connect({
    //             browserWSEndpoint: data.webSocketDebuggerUrl,
    //         }).then(async browser => {
    //             await new Promise(resolve => setTimeout(resolve, 5000));
    //
    //             // All pages
    //             const pages = await browser.pages();
    //
    //             // First page
    //             // const page = pages.at(0);
    //             const page = await browser.newPage();
    //
    //             if (!page) {
    //                 return "";
    //             }
    //
    //             await new Promise(resolve => setTimeout(resolve, 5000));
    //             const iframe = await TelegramService.getIFrame(page, url);
    //
    //             //
    //             await page.goto(iframe);
    //
    //             //  wait for the iframe to load
    //             await new Promise(resolve => setTimeout(resolve, 5000));
    //
    //             //
    //             const ls = await page.evaluate(() => {
    //                 console.log("Local storage: " + localStorage.getItem("auth-token2"), localStorage);
    //                 return localStorage.getItem("auth-token2");
    //             }) ?? "[]";
    //
    //             const js = JSON.parse(ls);
    //             if (js.length > 0) {
    //                 const token = js[0].token;
    //
    //                 // Write the toke to file
    //                 const filePath = "C:\\Users\\hiepp\\Downloads\\Compressed\\meme fi Cheat Full point\\token\\MemeFiToken.txt";
    //                 fs.writeFileSync(filePath, "Bearer " + token + "\n", 'utf8');
    //             }
    //
    //             logger.info(`Local storage: ${ls}`);
    //
    //             await browser.close();
    //
    //             res.send("Done");
    //         })
    //             .catch(error => logger.error(error));
    //     })
    //     .catch(error => logger.error(error));
});


app.listen(port, () => {
    logger.info(`Server is running at http://localhost:${port}`);
});
