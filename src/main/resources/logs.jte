@param String[][] logs

@for (String[] log : logs)
    <div class="mb-1 grid grid-cols-[6rem_5rem_1fr] gap-2 font-mono" data-level="${log[1]}">
        <span class="text-gray-400">${log[0]}</span>
        <span class="font-bold">${log[1]}</span>
        <span>${log[2]}</span>
    </div>
@endfor
