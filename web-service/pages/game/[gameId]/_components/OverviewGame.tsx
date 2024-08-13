import Game from "@/shared/types/game.t";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import GameStatusCell from "@/shared/layout-components/cell/GameStatusCell";
import OverviewLinkField from "@/shared/layout-components/overview/OverviewLinkField";
import DateUtil from "@/shared/utils/date.util";
import AddIcon from "@/shared/layout-components/icon/AddIcon";
import GameProfileService from "@/services/game-profile.service";
import Link from "next/link";

interface OverviewGameProps {
  game: Game
}

export default function OverviewGame({game}: OverviewGameProps) {

  const handleExportConfig = () => {
    GameProfileService.getConfig(game.gameId)
      .then((res) => {
        // Download file as json file
        const element = document.createElement("a");
        const file = new Blob([JSON.stringify(res)], {type: 'application/json'});
        element.href = URL.createObjectURL(file);
        element.download = game.fileConfigName;
        document.body.appendChild(element);
        element.click();
      })
  }

  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Game
        </div>

        <Link
          className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
          href={`/game/${game.gameId}/tdata`}
        >
          <AddIcon/>
          TData
        </Link>

        <button
          className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
          onClick={handleExportConfig}
        >
          <AddIcon/>
          Config
        </button>
      </div>

      <div className="box-body">
        <ul className="list-group">

          <OverviewField label="Id">
            {game.gameId}
          </OverviewField>

          <OverviewField label="Name">
            {game.name}
          </OverviewField>

          <OverviewField label="Type">
            {game.type}
          </OverviewField>

          <OverviewField label="Status">
            <GameStatusCell status={game.status}/>
          </OverviewField>

          <OverviewField label="Description">
            {game.description}
          </OverviewField>

          <OverviewLinkField
            label="Ref"
            link={game.refLink}
          />

          <OverviewField label="Duration">
            {game.durationInSecs} <span className="">secs</span>
          </OverviewField>

          <OverviewField label="Config Name">
            {game.fileConfigName}
          </OverviewField>

          <OverviewField label="Created At">
            {DateUtil.toFormattedString(game.createdAt)}
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>
  )
}
