import Profile from "@/shared/types/profile.t";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import ProfileStatusCell from "@/shared/layout-components/cell/ProfileStatusCell";
import ProxyCell from "@/shared/layout-components/cell/ProxyCell";
import ShopCell from "@/shared/layout-components/cell/ShopCell";
import GroupCell from "@/shared/layout-components/cell/GroupCell";
import DateUtil from "@/shared/utils/date.util";

interface OverviewProfileProps {
  profile: Profile
}

export default function OverviewProfile({profile}: OverviewProfileProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Profile
        </div>
      </div>

      <div className="box-body">
        <ul className="list-group">

          <OverviewField label="Id">
            {profile.profileId}
          </OverviewField>

          <OverviewField label="Phone">
            {profile.phoneNumber}
          </OverviewField>

          <OverviewField label="2Fa Code">
            {profile.fa2Code}
          </OverviewField>

          <OverviewField label="Description">
            {profile.description}
          </OverviewField>

          <OverviewField label="Location">
            {profile.location}
          </OverviewField>

          <OverviewField label="Type">
            {profile.type}
          </OverviewField>

          <OverviewField label="Status">
            <ProfileStatusCell status={profile.status}/>
          </OverviewField>

          <OverviewField label="Proxy">
            <ProxyCell proxy={profile.proxy}/>
          </OverviewField>

          <OverviewField label="Shop">
            <ShopCell shop={profile.shop}/>
          </OverviewField>

          <OverviewField label="Group">
            <GroupCell group={profile.group}/>
          </OverviewField>

          <OverviewField label="Created At">
            {DateUtil.toFormattedString(profile.createdAt)}
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>
  )
}
