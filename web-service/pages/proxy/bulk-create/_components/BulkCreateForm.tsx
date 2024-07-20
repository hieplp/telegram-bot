import Accordion from "@/shared/layout-components/accordions/accordion";
import CreateForm, {ProxyFomData} from "@/pages/proxy/create/_components/CreateForm";
import {Option} from "@/shared/layout-components/input/u-select";

interface BulkCreateFormProps {
  proxies: ProxyFomData[];
  disabled?: boolean;
  shopOptions: Option[];
  locationOptions: Option[];
  typeOptions: Option[];
}

export default function BulkCreateForm({
                                         proxies,
                                         disabled,
                                         shopOptions,
                                         typeOptions,
                                         locationOptions
                                       }: BulkCreateFormProps) {
  return (
    <div className="hs-accordion-group">
      {proxies.map((proxy, index) => (
        <Accordion
          key={index}
          title={`${proxy.host}:${proxy.port}:${proxy.username}:${proxy.password}`}
        >
          <CreateForm
            data={proxy}
            setData={() => {
            }}
            disabled={disabled}
            shopOptions={shopOptions}
            typeOptions={typeOptions}
            locationOptions={locationOptions}
          />
        </Accordion>
      ))}
    </div>
  )
}
