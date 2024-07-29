import Link from "next/link";

interface StatisticWidgetProps {
  title: string;
  value: number;
  percent?: number;
  percentLabel?: string;
  icon?: string;
  iconClassName?: string;
  link?: string;
}

export default function StatisticWidget({
                                          title,
                                          value,
                                          percent,
                                          percentLabel,
                                          icon,
                                          iconClassName,
                                          link
                                        }: StatisticWidgetProps) {
  return (
    <div className="box">
      <div className="box-body flex justify-between items-center">
        <div>
          <p className="mb-0 text-[#8c9097] dark:text-white/50">
            {title}
          </p>

          <h4 className="font-semibold mb-1 text-[1.5rem]">
            {value}
          </h4>

          {percent && (
            <span className="badge bg-success/10 text-success">
              {percent}% <i className="ti ti-trending-up"></i>
            </span>
          )}

          {percentLabel && (
            <span className="text-[#8c9097] dark:text-white/50 text-[0.6875rem] ms-1">
              {percentLabel}
            </span>
          )}

          <Link
            className="text-[#8c9097] dark:text-white/50 text-[0.813rem] hover:text-primary hover:underline flex items-center"
            href={link ?? "#"}
          >
            View All
            <i className="ti ti-arrow-narrow-right ms-1 font-semibold inline-block"></i>
          </Link>
        </div>

        <div>
          <span className={`avatar avatar-md !rounded-full text-[1.125rem] p-2 ${iconClassName}`}>
            <i className={`${icon} text-[1rem]`}></i>
          </span>
        </div>

      </div>
    </div>
  )
}
