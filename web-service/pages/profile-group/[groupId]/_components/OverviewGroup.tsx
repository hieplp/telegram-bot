import Group from "@/shared/types/group.t";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import React from "react";
import DateUtil from "@/shared/utils/date.util";
import ProfileGroupStatusCell from "@/shared/layout-components/cell/ProfileGroupStatusCell";

interface OverviewGroupProps {
  group: Group
}

export default function OverviewGroup({
                                        group
                                      }: OverviewGroupProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Group
        </div>
      </div>

      <div className="box-body">
        <ul className="list-group">

          <OverviewField label="Id">
            {group.groupId}
          </OverviewField>

          <OverviewField label="Name">
            {group.name}
          </OverviewField>

          <OverviewField label="Description">
            {group.description}
          </OverviewField>

          <OverviewField label="Type">
            {group.type}
          </OverviewField>

          <OverviewField label="Status">
            <ProfileGroupStatusCell status={group.status}/>
          </OverviewField>

          <OverviewField label={"Created At"}>
            {DateUtil.toFormattedString(group.createdAt)}
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>
  )
}
