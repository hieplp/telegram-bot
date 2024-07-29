import Game from "@/shared/types/game.t";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import GameStatusCell from "@/shared/layout-components/cell/GameStatusCell";
import OverviewLinkField from "@/shared/layout-components/overview/OverviewLinkField";
import DateUtil from "@/shared/utils/date.util";

interface OverviewGameProps {
  game: Game
}

export default function OverviewGame({game}: OverviewGameProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Game
        </div>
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

          <OverviewField label="Created At">
            {DateUtil.toFormattedString(game.createdAt)}
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>
  )
}
