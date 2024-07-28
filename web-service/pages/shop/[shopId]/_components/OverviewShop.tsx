import Shop from "@/shared/types/shop.t";
import React from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import OverviewField from "@/shared/layout-components/overview/OverviewField";
import OverviewLinkField from "@/shared/layout-components/overview/OverviewLinkField";
import ShopStatusCell from "@/shared/layout-components/cell/ShopStatusCell";
import DateUtil from "@/shared/utils/date.util";
import ProviderCell from "@/shared/layout-components/cell/ProviderCell";

interface OverviewShopProps {
  shop: Shop
}

export default function OverviewShop({
                                       shop
                                     }: OverviewShopProps) {
  return (
    <FullWidthLayout>
      <div className="box-header justify-between">
        <div className="box-title">
          Shop
        </div>
      </div>

      <div className="box-body">
        <ul className="list-group">

          <OverviewField label="Id">
            {shop.shopId}
          </OverviewField>

          <OverviewField label="Name">
            {shop.name}
          </OverviewField>

          <OverviewField label="Description">
            {shop.description}
          </OverviewField>

          <OverviewLinkField
            label="Link"
            link={shop.link}
          />

          <OverviewField label="Status">
            <ShopStatusCell status={shop.status}/>
          </OverviewField>

          <OverviewField label={"Created At"}>
            {DateUtil.toFormattedString(shop.createdAt)}
          </OverviewField>

          <OverviewField label={"Provider"}>
            <ProviderCell provider={shop.provider}/>
          </OverviewField>

        </ul>
      </div>

    </FullWidthLayout>
  )
}
