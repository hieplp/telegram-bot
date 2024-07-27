import Provider from "@/shared/types/provider.t";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import Link from "next/link";
import ProviderStatusCell from "@/shared/layout-components/cell/ProviderStatusCell";
import DateUtil from "@/shared/utils/date.util";

interface OverviewProviderProps {
  provider: Provider
}

export default function OverviewProvider({provider}: OverviewProviderProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Provider
        </div>
      </div>

      <div className="box-body">
        <ul className="list-group">

          <OverviewField label="Id">
            {provider.providerId}
          </OverviewField>

          <OverviewField label="Name">
            {provider.name}
          </OverviewField>

          <OverviewField label="Link">
            {provider.link ? (
              <Link href={provider.link}
                    className="text-primary hover:underline"
              >
                {provider.link}
              </Link>
            ) : "N/A"}
          </OverviewField>

          <OverviewField label="Description">
            {provider.description}
          </OverviewField>

          <OverviewField label="Status">
            <ProviderStatusCell status={provider.status}/>
          </OverviewField>

          <OverviewField label={"Type"}>
            {provider.type}
          </OverviewField>

          <OverviewField label={"Created At"}>
            {DateUtil.toFormattedString(provider.createdAt)}
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>
  )
}
