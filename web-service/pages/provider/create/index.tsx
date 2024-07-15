import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import CreateForm, {ProviderFomData} from "@/pages/provider/create/_components/CreateForm";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import {useRouter} from "next/router";
import ProviderType from "@/shared/constants/ProviderType";
import ProviderService from "@/services/provider.service";
import ToastUtil from "@/shared/utils/toast.util";

const ProviderCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = React.useState<ProviderFomData>({
    name: "",
    link: "",
    type: ProviderType.PROXY,
    description: "",
    providerId: ""
  });

  const [loading, setLoading] = React.useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
    ProviderService.create(data)
      .then(() => {
        ToastUtil.success("Provider created successfully");
        // Redirect to provider list
        router.push(PathConst.PROVIDER.LIST)
          .then(() => {
          })
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => {
        setLoading(false);
      })
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title={"Create Provider"}/>
      <PageHeader
        currentPage={"Create Provider"}
        activePage={"Providers"}
        mainPage={"Create Provider"}
        activePageLink={PathConst.PROVIDER.LIST}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Provider
          </div>
        </div>

        <div className="box-body">
          <CreateForm
            data={data}
            setData={setData}
            disabled={loading}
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

ProviderCreate.layout = LayoutConst.CONTENT

export default ProviderCreate
