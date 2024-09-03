import dotenv from "dotenv";
import express from "express";
import logger from "./util/logger";
import puppeteer from "puppeteer";
import GpmService from "./service/gpm.service";
import TelegramService from "./service/telegram.service";
import ThreadUtil from "./util/thread";
import SelectorConst from "./constant/SelectorConst";
import GameType from "./type/game.type";
import PageService from "./service/page.service";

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
        startBtn: SelectorConst.START_BTN,
        startBtnType: "selector",
        file: "blum.txt"
    },
    {
        name: "Match Quest",
        url: "https://web.telegram.org/k/#@MatchQuestBot",
        startBtn: "is-web-view reply-markup-button rp",
        startBtnType: "class",
        file: "match_quest.txt"
    },
    {
        name: "TimeFarm",
        url: "https://web.telegram.org/k/#@TimeFarmCryptoBot",
        startBtn: "#column-center > div.chats-container.tabs-container > div > div.bubbles.has-groups.scrolled-down > div.scrollable.scrollable-y > div.bubbles-inner.has-rights > section > div.bubbles-group.bubbles-group-last > div > div > div.reply-markup > div:nth-child(1) > button",
        startBtnType: "selector",
        file: "time_farm.txt"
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
        let page = await browser.newPage();

        for (const game of games) {

            await ThreadUtil.sleep(5);

            // Open a new page
            // let page = await browser.newPage();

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
});

app.get("/run", async (req, res) => {

    const profiles = [
        "b42c3b3b-9ec0-46d3-ac90-335e95e1befd",
        "b22b4a06-94b6-41bd-95f2-d0aac84a8c67",
        "6fd840b5-68d4-48e0-909a-51d123c5ea79",
        "218888ee-0f94-4a47-9893-932e7b423a97",
        "a74c508c-1a82-469c-88b8-34c70735bf56",
        "17788985-b69f-436d-abbf-775f8e383875",
        "9ec9269f-27bb-4d87-8df8-2149ceed2a7a",
        "5b763714-7ccf-4fcd-b5e4-b251fe717693",
        "cc8dbbcb-3ee1-4e82-bbff-13d9bd670e8b"
    ];

    let runningCount = 0;
    const maxConcurrent = 9;
    const queues = [...profiles];

    const runNext = () => {
        //
        if (queues.length === 0) {
            if (runningCount === 0) {
                logger.debug("All profiles are processed");
            }
            return;
        }

        //
        if (runningCount < maxConcurrent) {
            const profile = queues.shift();
            if (!profile) {
                return;
            }

            //
            runningCount++;

            TelegramService.processProfile(profile, games).then(() => {
                runningCount--;
                runNext();
            });
            runNext();
        }
    };

    // Start
    runNext();

    res.send({code: "2000",});
});


app.listen(port, () => {
    logger.info(`Server is running at http://localhost:${port}`);
});
