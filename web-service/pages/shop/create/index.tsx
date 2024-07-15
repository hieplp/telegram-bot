import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useMemo} from "react";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import CreateForm, {ShopFomData} from "@/pages/shop/create/_components/CreateForm";
import {useRouter} from "next/router";
import ProviderService from "@/services/provider.service";
import ToastUtil from "@/shared/utils/toast.util";
import {Option} from "@/shared/layout-components/input/u-select";
import ShopService from "@/services/shop.service";

const ShopCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = React.useState<ShopFomData>({
    name: "",
    link: "",
    description: ""
  });

  const [loading, setLoading] = React.useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const providersOptions = useMemo(() => {
    const options = [] as Option[];
    ProviderService.getAllProviders()
      .then((data) => {
        data.forEach((provider) => {
          options.push({
            value: provider.providerId,
            label: provider.name
          });
        })
      })
      .catch((error) => ToastUtil.error(error));
    return options;
  }, [])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
    ShopService.create(data)
      .then(() => {
        ToastUtil.success("Shop created successfully");
        router.push(PathConst.SHOP.LIST)
          .then(() => {
          })
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => {
        setLoading(false);
      });
  }

  return (
    <Fragment>
      <Seo title={"Create Provider"}/>
      <PageHeader
        currentPage={"Create Shop"}
        activePage={"Shops"}
        mainPage={"Create Shop"}
        activePageLink={PathConst.SHOP.LIST}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Shop
          </div>
        </div>

        <div className="box-body">
          <CreateForm
            data={data}
            setData={setData}
            disabled={loading}
            providersOptions={providersOptions}
          />
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Create"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ShopCreate.layout = LayoutConst.CONTENT;

export default ShopCreate;
