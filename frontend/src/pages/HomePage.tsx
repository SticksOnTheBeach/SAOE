
function HomePage() {
  return (
    <div className="flex min-h-[calc(100vh-64px)] justify-center ">
      <div className="flex w-full max-w-6xl flex-col text-center gap-10 px-4 sm:px-8">

        <div className="flex flex-col text-center gap-2 pt-5">
          <h1 className="text-5xl text-[#B51621]">BIENVENUE SUR SAOE</h1>
          <h2 className="text-3xl text-[#B51621]">Le système de génération de plan de classe</h2>
        </div> 

        <div className="bg-gray-100 rounded-2xl p-3 2xl:p-4">
          <h2 className="text-2xl text-[#4D4D4D] pb-3">Plans de classe récents</h2>
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-2 2xl:gap-3">
            <div className="cursor-pointer group flex items-center justify-center min-w-0 overflow-hidden p-3 rounded-2xl bg-gray-200 hover:bg-gray-300">
              <div className="w-full min-w-0">
                <p className="text-lg xl:text-xl truncate text-center text-[#4D4D4D] select-none">R50/BUT1</p>
                <div className="flex mt-2 visible md:invisible md:group-hover:visible md:group-focus-within:visible">
                  <img src="/eye.svg" alt="Modifier" title="Modifier" className="w-full h-8 object-contain bg-gray-400 p-1.5 rounded-md hover:bg-gray-500"/>
                </div>
              </div>
            </div>
            <div className="cursor-pointer group flex items-center justify-center min-w-0 overflow-hidden p-3 rounded-2xl bg-gray-200 hover:bg-gray-300">
              <div className="w-full min-w-0">
                <p className="text-lg xl:text-xl truncate text-center text-[#4D4D4D] select-none">R50/BUT1</p>
                <div className="flex mt-2 visible md:invisible md:group-hover:visible md:group-focus-within:visible">
                  <img src="/eye.svg" alt="Modifier" title="Modifier" className="w-full h-8 object-contain bg-gray-400 p-1.5 rounded-md hover:bg-gray-500"/>
                </div>
              </div>
            </div>
            <div className="cursor-pointer group flex items-center justify-center min-w-0 overflow-hidden p-3 rounded-2xl bg-gray-200 hover:bg-gray-300">
              <div className="w-full min-w-0">
                <p className="text-lg xl:text-xl truncate text-center text-[#4D4D4D] select-none">R50/BUT1</p>
                <div className="flex mt-2 visible md:invisible md:group-hover:visible md:group-focus-within:visible">
                  <img src="/eye.svg" alt="Modifier" title="Modifier" className="w-full h-8 object-contain bg-gray-400 p-1.5 rounded-md hover:bg-gray-500"/>
                </div>
              </div>
            </div>
            <div className="cursor-pointer group flex items-center justify-center min-w-0 overflow-hidden p-3 rounded-2xl bg-gray-200 hover:bg-gray-300">
              <div className="w-full min-w-0">
                <p className="text-lg xl:text-xl truncate text-center text-[#4D4D4D] select-none">R50/BUT1</p>
                <div className="flex mt-2 visible md:invisible md:group-hover:visible md:group-focus-within:visible">
                  <img src="/eye.svg" alt="Modifier" title="Modifier" className="w-full h-8 object-contain bg-gray-400 p-1.5 rounded-md hover:bg-gray-500"/>
                </div>
              </div>
            </div>
            <div className="cursor-pointer group flex items-center justify-center min-w-0 overflow-hidden p-3 rounded-2xl bg-gray-200 hover:bg-gray-300">
              <div className="w-full min-w-0">
                <p className="text-lg xl:text-xl truncate text-center text-[#4D4D4D] select-none">R50/BUT1</p>
                <div className="flex mt-2 visible md:invisible md:group-hover:visible md:group-focus-within:visible">
                  <img src="/eye.svg" alt="Modifier" title="Modifier" className="w-full h-8 object-contain bg-gray-400 p-1.5 rounded-md hover:bg-gray-500"/>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

    </div>
  )
}
export default HomePage
