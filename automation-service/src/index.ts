import dotenv from "dotenv";
import express from "express";
import logger from "./util/logger";
import puppeteer from "puppeteer";
import GpmService from "./service/gpm.service";
import TelegramService from "./service/telegram.service";
import ThreadUtil from "./util/thread";
import SelectorConst from "./constant/SelectorConst";
import GameType from "./type/game.type";
import BlumService from "./service/blum.service";
import MqService from "./service/mq.service";
import KoloService from "./service/kolo.service";
import TimeFarmService from "./service/timefarm.service";
import TomaService from "./service/toma.service";
import MajorService from "./service/major.service";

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
        // "b42c3b3b-9ec0-46d3-ac90-335e95e1befd",
        // "b22b4a06-94b6-41bd-95f2-d0aac84a8c67",
        // "6fd840b5-68d4-48e0-909a-51d123c5ea79",
        // "218888ee-0f94-4a47-9893-932e7b423a97",
        // "a74c508c-1a82-469c-88b8-34c70735bf56",
        // "17788985-b69f-436d-abbf-775f8e383875",
        // "9ec9269f-27bb-4d87-8df8-2149ceed2a7a",
        // "5b763714-7ccf-4fcd-b5e4-b251fe717693",
        // "cc8dbbcb-3ee1-4e82-bbff-13d9bd670e8b",
        "4ca8b880-3e03-4ad1-9c35-5c9f920e3111",
        "96efacb0-4838-4f4b-984e-458023365170",
        "cbcef6f3-e2e3-4c3b-87cc-50022a98b533",
        "f1a40b0c-e3df-4d29-a0bf-43d7c6575570",
        "5810fc44-5379-4928-a8d8-438deeec8e13",
        "ed3d0037-3370-43f4-b279-6cbdc689f975",
        "5c19d221-6e64-41b7-aa91-6e076d337db1",
        "2d9d1c8a-0dbb-4d4d-88f8-618bd94c112e",

    ];

    await processProfiles(profiles, async (profileId) => {
        await TelegramService.processProfile(profileId, games);
        return true;
    });

    res.send({code: "2000",});
});

app.get("/ref", async (req, res) => {
    try {

        const games = [
            {
                name: "Blum",
                url: "https://t.me/blum/app?startapp=ref_lSrraJwTWU",
                type: "blum"
            },
            {
                name: "Match Quest",
                url: "https://t.me/MatchQuestBot/start?startapp=ff89eb104ee4546108bd876b8f340c2e",
                type: "mq"
            },
            // {
            //     name: "Kolo",
            //     url: "https://t.me/kolo?start=ref_6440117952",
            //     type: "kolo"
            // },
            {
                name: "TimeFarm",
                url: "https://t.me/TimeFarmCryptoBot?start=1oGMVCPny69ZflfYl",
                type: "time-farm"
            },
            {
                name: "Toma",
                url: "https://t.me/Tomarket_ai_bot/app?startapp=r-00001GvF",
                type: "toma"
            },
            // {
            //     name: "Major",
            //     url: "https://t.me/major/start?startapp=6440117952",
            //     type: "major"
            // }
        ] as GameType[];

        const profileIds = [
            // "a1245e8e-acc0-4cf6-8571-483be2ce84a8",
            // "0d6e0da0-9158-42a5-91ab-898a641ae555",
            // "b3439ce7-badd-44d1-b332-79730892f057",
            // "23196e89-f6f3-4a47-8c9e-c9ba2c7bfc98",
            // "e68bb2ef-0a02-4107-9dd5-9c1811680a80",
            // "cdeefbf0-ba69-4238-a1d8-221eff277d56",
            // "73876d76-e6f6-4370-bf01-a1888aae001a",
            // "c0b42766-784f-4865-976b-ce8e0ab9449c",
            // "8600972f-6ab7-4519-bec3-2b50a2f636b0",
            // "4ca8b880-3e03-4ad1-9c35-5c9f920e3111",
            // "96efacb0-4838-4f4b-984e-458023365170",
            // "cbcef6f3-e2e3-4c3b-87cc-50022a98b533",
            // "f1a40b0c-e3df-4d29-a0bf-43d7c6575570",
            // "5810fc44-5379-4928-a8d8-438deeec8e13",
            // "ed3d0037-3370-43f4-b279-6cbdc689f975",
            // "5c19d221-6e64-41b7-aa91-6e076d337db1",
            // "2d9d1c8a-0dbb-4d4d-88f8-618bd94c112e",

            // "f210ec51-ac5b-45fc-9922-aa37d2e61ea4",
            // "40e0b4c5-7e18-4064-94e7-b37c95846db2",
            // "b20ff096-6734-4fe0-92f3-e40a06ea6bb3",
            // "5c88500d-5b76-4698-a99a-91fcc3866cf6",
            // "3e73224d-238e-43a1-b13e-e42af41f5103",
            // "96d03a4f-4eb2-49d2-970c-28d3dc63caa9",
            // "4411293e-e74c-46f8-a059-fcbf8534d6b0",
            // "f44bef0f-dc01-486c-ab19-dc0c1d8438b9",
            // "abd57c60-7d2b-470f-a1d9-fb487c7a32a3",

            // US_4_4
            "fd65e890-a612-4c0a-b113-74d736566e51",
            "1e415722-09f3-4434-b879-b9d7e4a03208",
            "6a3ab380-a97d-4a01-834a-90f5b18192c1",
            "2867bff0-6c9c-4d4f-a7d6-5615b2d4cead",
            "5e9a800a-f418-46f1-adf0-e191fda32818",
            "bdd5d196-6075-4a5c-a4dc-64e9b45d9d40",
            "e6925bc6-d810-494b-bcc0-94d7c607cb3c",
            "6c48d062-9930-416c-9a21-ce0bbdc70ee9",
            "c9650a93-672d-4962-8930-3a234ed39ba8"

        ];

        // #root > div > div > div.px-8.mb-\[44px\] > div
        // #root > div > div > div > div > div.top-0.left-0.h-dvh.w-dvw.z-\[2\].fixed > div > div.container.false > div
        // #root > div > div > div > div > footer > a:nth-child(1)
        // #root > div > div > div > div > div.min-page-content-height > div:nth-child(5) > div.mx-4.rounded-2xl.tg-bg.py-\[4px\] > div > div:nth-child(2)
        // #root > div > div > div > div > div:nth-child(2) > div > div.mt-6.flex.flex-col.gap-\[8px\] > div._button_l68gw_1
        // #column-center > div > div > div.sidebar-header.topbar.has-avatar.is-pinned-message-shown > div.chat-info-container > div.chat-utils > button.btn-primary.btn-color-primary.chat-join.rp
        // #root > div > div > div > div > div:nth-child(2) > div > div.mt-6.flex.flex-col.gap-\[8px\] > div.h-\[50px\].px-6.flex.relative.items-center.justify-center.w-full.rounded-xl.button-bg-opacity.overflow-hidden.cursor-pointer.undefined

        await processProfiles(profileIds, async (profileId) => {
            logger.debug(`Open profile: ${profileId}`);

            // Open profile
            const profile = await GpmService.openProfile(profileId);

            // Wait for the browser to open
            await ThreadUtil.sleep(15);

            // Get the browser information
            const gpmBrowser = await GpmService.getBrowser(profile.remoteDebuggingAddress);

            // Connect to the browser
            const browser = await puppeteer.connect({
                browserWSEndpoint: gpmBrowser.webSocketDebuggerUrl,
            });

            await ThreadUtil.sleep(15);

            let page;
            let isDone = true;
            for (const game of games) {
                try {
                    logger.info(`Processing game: ${game.name} for profile: ${profileId}`)
                    page = await browser.newPage();
                    switch (game.type) {
                        case "blum":
                            await BlumService.loginFirstTime(page, game);
                            break;
                        case "mq":
                            await MqService.loginFirstTime(page, game);
                            break;
                        case "kolo":
                            await KoloService.loginFirstTime(page, game);
                            break;
                        case "time-farm":
                            await TimeFarmService.loginFirstTime(page, game);
                            break;
                        case "toma":
                            await TomaService.loginFirstTime(page, game);
                            break;
                        case "major":
                            await MajorService.loginFirstTime(page, game);
                    }
                    await page.close();
                } catch (e) {
                    logger.error(e);
                    if ((e + "").includes("Frame not found")) {
                        isDone = false;
                    }
                }
            }

            //
            logger.info(`Profile ${profileId} is done`);
            await browser.close();

            return isDone;
        });

        res.send({code: "2000"});
    } catch (e) {
        logger.error(e);
        res.send({code: "5000"});
    }
});

const processProfiles = async (profileIds: string[], processProfile: (profile: string) => Promise<boolean>) => {
    let runningCount = 0;
    const maxConcurrent = 9;
    const queues = [...profileIds];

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
            processProfile(profile).then((completed) => {
                if (!completed) {
                    // queues.push(profile);
                }
                runningCount--;
                runNext();
            })
            runNext();
        }
    };

    runNext();
}

app.listen(port, () => {
    logger.info(`Server is running at http://localhost:${port}`);
});
