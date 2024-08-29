import winston, {createLogger, format, transports} from "winston";
import fs from "fs";

const {combine, timestamp, printf, colorize} = format;

const customFormat = printf(({level, message, timestamp}) => {
    return `${timestamp} [${level}]: ${message}`;
});

class Logger {
    logger: winston.Logger;

    constructor() {
        this.logger = createLogger({
            level: "debug",
            format: combine(
                timestamp({
                    format: "YYYY-MM-DD HH:mm:ss",
                }),
                colorize(),
                customFormat
            ),
            transports: [
                new transports.File({filename: "log/app.log"}),
                new transports.Console(),
            ],
            exceptionHandlers: [
                new transports.File({filename: "log/app.log"}),
                new transports.Console(),
            ],
            rejectionHandlers: [
                new transports.File({filename: "log/app.log"}),
                new transports.Console(),
            ],
        });
    }

    info(message: any) {
        this.logger.info(message);
    }

    warn(message: any) {
        this.logger.warn(message);
    }

    error(message: any) {
        this.logger.error(message);
    }

    debug(message: any) {
        this.logger.debug(message);
    }

    setLevel(level: string) {
        this.logger.level = level;
    }

    clear() {
        fs.truncate("log/app.log", 0, (err) => {
            if (err) {
                this.logger.error("Failed to clear the log file: " + err.message);
            } else {
                this.logger.info("Log file cleared");
            }
        });
    }
}

export default new Logger();