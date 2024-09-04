export default interface GameType {
    name: string;
    url: string;
    startBtn: string;
    startBtnType?: "class" | "id" | "name" | "selector" | "xpath";
    file: string;
    type: "blum" | "mq" | "kolo" | "time-farm" | "toma" | "major";
}